package com.example.messageapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// トーク画面：左にトークできる相手の一覧、右に選んだ相手とのメッセージ
//   GET  /talk        … 一覧だけ（右側は「相手を選んでください」）
//   GET  /talk/{id}   … 番号 id の相手とのトークを開く
//   POST /talk/{id}   … 番号 id の相手にメッセージを送る
@Controller
public class TalkController {

    private static final int MAX_LENGTH = 1000; // メッセージの最大文字数

    private final UserRepository users;
    private final FriendshipRepository friendships;
    private final MessageRepository messages;

    public TalkController(UserRepository users, FriendshipRepository friendships,
                          MessageRepository messages) {
        this.users = users;
        this.friendships = friendships;
        this.messages = messages;
    }

    // トーク一覧だけを表示する
    @GetMapping("/talk")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        model.addAttribute("partners", partnersOf(userId));
        model.addAttribute("active", "talk"); // 下のメニューで「トーク」を選択中にする
        return "talk/index";
    }

    // 相手を選んで、その人とのトークを表示する
    @GetMapping("/talk/{partnerId}")
    public String show(@SessionAttribute("userId") Long userId,
                       @PathVariable Long partnerId,
                       Model model, RedirectAttributes redirect) {
        List<User> partners = partnersOf(userId);
        Optional<User> partner = find(partners, partnerId);
        if (partner.isEmpty()) {
            // URLの番号を書き換えて、関係のない人のトークを見ようとした場合など
            redirect.addFlashAttribute("alert", "その相手とはトークできません");
            return "redirect:/talk";
        }
        model.addAttribute("partners", partners);
        model.addAttribute("partner", partner.get());
        model.addAttribute("messages", messages.findConversation(userId, partnerId));
        model.addAttribute("active", "talk");
        return "talk/index";
    }

    // 送信ボタンが押されたとき
    @PostMapping("/talk/{partnerId}")
    public String send(@SessionAttribute("userId") Long userId,
                       @PathVariable Long partnerId,
                       @RequestParam String body,
                       RedirectAttributes redirect) {
        Optional<User> partner = find(partnersOf(userId), partnerId);
        if (partner.isEmpty()) {
            redirect.addFlashAttribute("alert", "その相手とはトークできません");
            return "redirect:/talk";
        }

        // 入力のチェック。前後の空白・改行を取り除いてから確かめる
        String text = body.strip();
        String error = null;
        if (text.isEmpty()) {
            error = "メッセージを入力してください";
        } else if (text.length() > MAX_LENGTH) {
            error = "メッセージは" + MAX_LENGTH + "文字以内にしてください";
        }
        if (error != null) {
            redirect.addFlashAttribute("alert", error);
            redirect.addFlashAttribute("draft", body); // 打った文字を消さずに戻す
            return "redirect:/talk/" + partnerId;
        }

        // 送った人はセッションの userId から決める（画面からは受け取らない＝なりすまし防止）
        User me = users.findById(userId).orElseThrow();
        messages.save(new Message(me, partner.get(), text));

        // 送信後は同じトーク画面に戻す（再読み込みで二重送信にならないように：PRGパターン）
        return "redirect:/talk/" + partnerId;
    }

    // 送信取消ボタンが押されたとき
    //   POST /talk/{相手の番号}/messages/{メッセージの番号}/unsend
    @PostMapping("/talk/{partnerId}/messages/{messageId}/unsend")
    public String unsend(@SessionAttribute("userId") Long userId,
                         @PathVariable Long partnerId,
                         @PathVariable Long messageId,
                         RedirectAttributes redirect) {
        Message message = messages.findById(messageId).orElse(null);
        // 取り消せるのは「自分が送った」「この相手とのトークの」「まだ取り消していない」メッセージだけ
        // （番号は書き換えられるので、他人のメッセージや別のトークのメッセージを消されないようにサーバーで確かめる）
        if (message == null
                || !message.getSender().getId().equals(userId)
                || !message.getReceiver().getId().equals(partnerId)
                || message.isUnsent()) {
            redirect.addFlashAttribute("alert", "このメッセージは取り消せません");
            return "redirect:/talk/" + partnerId;
        }
        message.unsend();
        messages.save(message);
        return "redirect:/talk/" + partnerId;
    }

    // トークできる相手 = 自分が友だちに追加した人 ＋ 自分にメッセージを送ってきた人
    // （LINEのように、相手から先にメッセージが来たら、追加していなくても返信できる）
    private List<User> partnersOf(Long userId) {
        List<User> result = new ArrayList<>();
        for (Friendship f : friendships.findByUserIdOrderByIdAsc(userId)) {
            result.add(f.getFriend());
        }
        for (User sender : messages.findSendersTo(userId)) {
            if (find(result, sender.getId()).isEmpty()) { // 同じ人を2回並べない
                result.add(sender);
            }
        }
        return result;
    }

    private Optional<User> find(List<User> list, Long id) {
        return list.stream().filter(u -> u.getId().equals(id)).findFirst();
    }
}
