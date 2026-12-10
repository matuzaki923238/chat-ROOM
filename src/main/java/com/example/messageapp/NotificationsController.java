package com.example.messageapp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

// 通知画面：自分あての「お知らせ」を、新しい順に並べる
//   ・〇〇さんから新しいメッセージが △件 あります（押すとトークを開く）
//   ・〇〇さんがあなたを友だちに追加しました（まだ追加していなければ「追加」ボタン）
//
// 通知専用のテーブルは作らず、今あるテーブル（messages、friendships、talk_reads）から、その場で組み立てる
// → メッセージを読んだり友だちに追加し返したりすると、通知の内容も自然に変わる
@Controller
public class NotificationsController {

    // 通知1件分（画面に渡す入れ物）
    //   type    … "message"（新しいメッセージ）か "friend"（友だちに追加された）
    //   user    … 相手
    //   time    … 並べる順番と表示に使う日時（古いデータでは空のことがある）
    //   count   … 新しいメッセージの件数（message のときだけ）
    //   preview … いちばん新しいメッセージの本文（message のときだけ）
    //   canAddBack … 自分はまだ相手を追加していない（friend のときだけ。「追加」ボタンを出す）
    public record Notice(String type, User user, LocalDateTime time,
                         long count, String preview, boolean canAddBack) {
    }

    private final MessageRepository messages;
    private final FriendshipRepository friendships;
    private final UnreadCounter unreadCounter;

    public NotificationsController(MessageRepository messages, FriendshipRepository friendships,
                                   UnreadCounter unreadCounter) {
        this.messages = messages;
        this.friendships = friendships;
        this.unreadCounter = unreadCounter;
    }

    @GetMapping("/notifications")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        List<Notice> notices = new ArrayList<>();

        // 1. 新しいメッセージ：自分に送ってきた人ごとに、まだ読んでいない数を数える
        for (User sender : messages.findSendersTo(userId)) {
            long n = unreadCounter.count(userId, sender.getId());
            if (n == 0) {
                continue; // 全部読んでいる人は通知に出さない
            }
            Optional<Message> latest = messages
                    .findFirstBySenderIdAndReceiverIdAndUnsentAtIsNullOrderByCreatedAtDescIdDesc(sender.getId(), userId);
            notices.add(new Notice("message", sender,
                    latest.map(Message::getCreatedAt).orElse(null), n,
                    latest.map(Message::getBody).orElse(""), false));
        }

        // 2. 友だちに追加された：自分を追加した人ごとに1件
        for (Friendship f : friendships.findByFriendIdOrderByIdDesc(userId)) {
            User adder = f.getUser();
            boolean added = friendships.existsByUserIdAndFriendId(userId, adder.getId());
            notices.add(new Notice("friend", adder, f.getCreatedAt(), 0, null, !added));
        }

        // 新しい順に並べる（日時が空の古いデータは最後）
        notices.sort(Comparator.comparing(Notice::time,
                Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder())));

        model.addAttribute("notices", notices);
        model.addAttribute("active", "notice"); // 下のメニューで「通知」を選択中にする
        return "notifications/index";
    }
}
