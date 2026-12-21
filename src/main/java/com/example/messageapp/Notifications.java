package com.example.messageapp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

// 通知を組み立てる係。通知画面（NotificationsController）と、
// 下のメニューの「通知」の数字（UnreadTotalInterceptor）の両方で使うので、1か所にまとめている
//
// 通知専用のテーブルは作らず、今あるテーブル（messages、friendships、talk_reads）から、その場で組み立てる
// → メッセージを読んだり友だちに追加し返したりすると、通知の内容も自然に変わる
@Component
public class Notifications {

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

    public Notifications(MessageRepository messages, FriendshipRepository friendships,
                         UnreadCounter unreadCounter) {
        this.messages = messages;
        this.friendships = friendships;
        this.unreadCounter = unreadCounter;
    }

    // 自分あての通知を、新しい順に並べて返す
    public List<Notice> listFor(Long userId) {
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
        return notices;
    }

    // まだ見ていない通知の数（下のメニューの「通知」に出す数）
    // = 通知画面を最後に開いた日時より後の通知。一度も開いていなければ全部
    public long unseenCount(User me) {
        LocalDateTime seenAt = me.getNotificationsSeenAt();
        return listFor(me.getId()).stream()
                .filter(n -> seenAt == null || (n.time() != null && n.time().isAfter(seenAt)))
                .count();
    }
}
