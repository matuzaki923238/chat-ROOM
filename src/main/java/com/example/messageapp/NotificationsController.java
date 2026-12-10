package com.example.messageapp;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

// 通知画面：自分あての「お知らせ」を、新しい順に並べる
//   ・〇〇さんから新しいメッセージが △件 あります（押すとトークを開く）
//   ・〇〇さんがあなたを友だちに追加しました（まだ追加していなければ「追加」ボタン）
// 通知の組み立ては Notifications.java が行う
@Controller
public class NotificationsController {

    private final UserRepository users;
    private final Notifications notifications;

    public NotificationsController(UserRepository users, Notifications notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    @GetMapping("/notifications")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        model.addAttribute("notices", notifications.listFor(userId));

        // 通知画面を開いたので「ここまで見た」と記録する（下のメニューの「通知」の数字が消える）
        User me = users.findById(userId).orElseThrow();
        me.setNotificationsSeenAt(LocalDateTime.now());
        users.save(me);

        model.addAttribute("active", "notice"); // 下のメニューで「通知」を選択中にする
        return "notifications/index";
    }
}
