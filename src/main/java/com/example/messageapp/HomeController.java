package com.example.messageapp;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

// ホーム画面（トップ）。ログインに成功すると、ここに移る
// 守り（LoginInterceptor）が先に動くので、未ログインではここに来られない
@Controller
public class HomeController {

    private final UserRepository users;
    private final FriendshipRepository friendships;
    private final UnreadCounter unreadCounter;

    public HomeController(UserRepository users, FriendshipRepository friendships,
                          UnreadCounter unreadCounter) {
        this.users = users;
        this.friendships = friendships;
        this.unreadCounter = unreadCounter;
    }

    // @SessionAttribute("userId") … ログインのときにセッションに保存した利用者の番号を受け取る
    @GetMapping("/")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        // ユーザー名がまだ無い人は、ログインのあと先に名前の入力画面へ送る
        // （新規登録の機能を作ったときに、名前が空のまま登録された人のため）
        User me = users.findById(userId).orElseThrow();
        if (me.getName() == null || me.getName().isBlank()) {
            return "redirect:/profile/edit";
        }

        // 自分が追加した友だちを、追加した順に取り出して画面に渡す
        // （friendships テーブルの行から、相手（friend）の利用者だけを取り出す）
        List<User> friends = friendships.findByUserIdOrderByIdAsc(userId).stream()
                .map(Friendship::getFriend)
                .toList();
        model.addAttribute("friends", friends);
        // 友だちごとの、まだ読んでいないメッセージの数（名前の右に数字で出す）
        model.addAttribute("unread", unreadCounter.countFor(userId, friends));
        // 下のメニューで「ホーム」を選択中の色にするための目印
        model.addAttribute("active", "home");
        return "index";
    }
}
