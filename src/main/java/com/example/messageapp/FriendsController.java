package com.example.messageapp;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 友だち追加：メールアドレスで相手を探して、友だちに追加する
//   GET  /friends/add          … 検索画面
//   GET  /friends/add?email=…  … 検索結果（見つかった人と「追加」ボタン）
//   POST /friends              … 追加する
@Controller
public class FriendsController {

    private final UserRepository users;
    private final FriendshipRepository friendships;

    public FriendsController(UserRepository users, FriendshipRepository friendships) {
        this.users = users;
        this.friendships = friendships;
    }

    // 検索画面と検索結果。検索は「データを変えない」のでGETで送る（URLに ?email=… が付く）
    @GetMapping("/friends/add")
    public String search(@SessionAttribute("userId") Long userId,
                         @RequestParam(required = false) String email,
                         Model model) {
        model.addAttribute("active", "home"); // 下のメニューは「ホーム」を選択中にする

        // まだ検索していない（初めて開いた）ときは、入力欄だけ出す
        if (email == null || email.isBlank()) {
            return "friends/add";
        }
        String trimmed = email.strip();
        model.addAttribute("email", trimmed); // 入力欄に検索した文字を残す

        Optional<User> found = users.findByEmail(trimmed);
        if (found.isEmpty()) {
            model.addAttribute("alert", "そのメールアドレスの利用者は見つかりません");
        } else if (found.get().getId().equals(userId)) {
            model.addAttribute("alert", "自分自身は追加できません");
        } else {
            // 見つかった人を画面に渡す。すでに友だちなら「追加」ボタンの代わりに「友だちです」と出す
            model.addAttribute("found", found.get());
            model.addAttribute("alreadyFriend",
                    friendships.existsByUserIdAndFriendId(userId, found.get().getId()));
        }
        return "friends/add";
    }

    // 「追加」ボタンが押されたとき。データを変えるのでPOSTで送る
    @PostMapping("/friends")
    public String add(@SessionAttribute("userId") Long userId,
                      @RequestParam Long friendId,
                      @RequestParam(required = false) String back,
                      RedirectAttributes redirect) {
        // 追加したあとに戻る画面。通知画面の「追加」ボタンから来たときは通知画面に戻す
        // （戻り先は決まった値だけを受け付ける。画面から好きなURLを渡されて、外のサイトに飛ばされないように）
        String after = "notifications".equals(back) ? "redirect:/notifications" : "redirect:/";
        // 画面から来た番号は書き換えられているかもしれないので、サーバー側でもう一度チェックする
        User friend = users.findById(friendId).orElse(null);
        if (friend == null || friend.getId().equals(userId)) {
            redirect.addFlashAttribute("alert", "友だちに追加できませんでした");
            return "redirect:/friends/add";
        }
        if (friendships.existsByUserIdAndFriendId(userId, friendId)) {
            redirect.addFlashAttribute("notice", friend.getName() + "さんはすでに友だちです");
            return after;
        }

        // 「自分」はセッションの userId から決める（画面からは受け取らない）
        User me = users.findById(userId).orElseThrow();
        friendships.save(new Friendship(me, friend));

        redirect.addFlashAttribute("notice", friend.getName() + "さんを友だちに追加しました");
        return after;
    }
}
