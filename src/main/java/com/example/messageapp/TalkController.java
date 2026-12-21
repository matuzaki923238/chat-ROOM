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
//   POST /talk/{id}/messages/{mid}/unsend … 自分のメッセージの送信を取り消す
//   POST /talk/{id}/delete … 番号 id の相手とのトークを、自分の画面から削除する
@Controller
public class TalkController {

    private static final int MAX_LENGTH = 1000; // メッセージの最大文字数

    private final UserRepository users;
    private final FriendshipRepository friendships;
    private final MessageRepository messages;
    private final TalkDeletionRepository deletions;
    private final TalkReadRepository reads;
    private final UnreadCounter unreadCounter;

    public TalkController(UserRepository users, FriendshipRepository friendships,
                          MessageRepository messages, TalkDeletionRepository deletions,
                          TalkReadRepository reads, UnreadCounter unreadCounter) {
        this.users = users;
        this.friendships = friendships;
        this.messages = messages;
        this.deletions = deletions;
        this.reads = reads;
        this.unreadCounter = unreadCounter;
    }

    // トーク一覧だけを表示する
    @GetMapping("/talk")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        List<User> listed = listedPartners(userId);
        model.addAttribute("partners", listed);
        // 相手ごとの、まだ読んでいないメッセージの数（名前の右に数字で出す）
        model.addAttribute("unread", unreadCounter.countFor(userId, listed));
        model.addAttribute("active", "talk"); // 下のメニューで「トーク」を選択中にする
        return "talk/index";
    }

    // 相手を選んで、その人とのトークを表示する
    @GetMapping("/talk/{partnerId}")
    public String show(@SessionAttribute("userId") Long userId,
                       @PathVariable Long partnerId,
                       Model model, RedirectAttributes redirect) {
        Optional<User> partner = find(partnersOf(userId), partnerId);
        if (partner.isEmpty()) {
            // URLの番号を書き換えて、関係のない人のトークを見ようとした場合など
            redirect.addFlashAttribute("alert", "その相手とはトークできません");
            return "redirect:/talk";
        }
        // トークを開いたので「ここまで読んだ」と記録する（この相手の数字が消える）
        // 3秒ごとの自動更新もこの画面を読み直すので、開いている間に来たメッセージも読んだことになる
        markRead(userId, partner.get());

        // 左の一覧。削除したトークをホームの友だち一覧から開き直したときは、一覧の先頭に出して選択中にする
        List<User> listed = listedPartners(userId);
        if (find(listed, partnerId).isEmpty()) {
            listed.add(0, partner.get());
        }
        model.addAttribute("partners", listed);
        model.addAttribute("unread", unreadCounter.countFor(userId, listed));
        model.addAttribute("partner", partner.get());
        model.addAttribute("messages", visibleConversation(userId, partnerId));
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

    // トーク削除ボタンが押されたとき
    // メッセージは消さず、「いつ削除したか」を記録するだけ。相手の画面のトークはそのまま残る
    @PostMapping("/talk/{partnerId}/delete")
    public String delete(@SessionAttribute("userId") Long userId,
                         @PathVariable Long partnerId,
                         RedirectAttributes redirect) {
        Optional<User> partner = find(partnersOf(userId), partnerId);
        if (partner.isEmpty()) {
            redirect.addFlashAttribute("alert", "その相手とはトークできません");
            return "redirect:/talk";
        }
        // すでに削除したことがあれば日時を今に更新、無ければ新しく記録する
        Optional<TalkDeletion> existing = deletions.findByUserIdAndPartnerId(userId, partnerId);
        if (existing.isPresent()) {
            existing.get().renew();
            deletions.save(existing.get());
        } else {
            User me = users.findById(userId).orElseThrow();
            deletions.save(new TalkDeletion(me, partner.get()));
        }
        redirect.addFlashAttribute("notice", partner.get().getName() + "とのトークを削除しました");
        return "redirect:/talk";
    }

    // 「ここまで読んだ」の記録。すでにあれば日時を今に更新、無ければ新しく作る
    private void markRead(Long userId, User partner) {
        Optional<TalkRead> existing = reads.findByUserIdAndPartnerId(userId, partner.getId());
        if (existing.isPresent()) {
            existing.get().renew();
            reads.save(existing.get());
        } else {
            User me = users.findById(userId).orElseThrow();
            reads.save(new TalkRead(me, partner));
        }
    }

    // 自分に見せるトーク = 2人の間のメッセージのうち、自分がトークを削除した日時より後のものだけ
    private List<Message> visibleConversation(Long userId, Long partnerId) {
        List<Message> all = messages.findConversation(userId, partnerId);
        Optional<TalkDeletion> deletion = deletions.findByUserIdAndPartnerId(userId, partnerId);
        if (deletion.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(m -> m.getCreatedAt().isAfter(deletion.get().getDeletedAt()))
                .toList();
    }

    // 左の一覧に出す相手 = トークできる相手から、「削除して、その後メッセージが無い」相手を除いたもの
    // （削除したあとに相手からメッセージが来たら、また一覧に出る）
    private List<User> listedPartners(Long userId) {
        List<User> result = new ArrayList<>();
        for (User p : partnersOf(userId)) {
            boolean deleted = deletions.findByUserIdAndPartnerId(userId, p.getId()).isPresent();
            if (!deleted || !visibleConversation(userId, p.getId()).isEmpty()) {
                result.add(p);
            }
        }
        return result;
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
