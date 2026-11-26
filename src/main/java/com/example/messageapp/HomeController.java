package com.example.messageapp;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

// ホーム画面（トップ）。ログインに成功すると、ここに移る
// 守り（LoginInterceptor）が先に動くので、未ログインではここに来られない
@Controller
public class HomeController {

    private final UserRepository users;

    public HomeController(UserRepository users) {
        this.users = users;
    }

    // @SessionAttribute("userId") … ログインのときにセッションに保存した利用者の番号を受け取る
    @GetMapping("/")
    public String index(@SessionAttribute("userId") Long userId, Model model) {
        // 自分以外の利用者を「友だち」として画面に渡す
        // （友だち追加の機能ができるまでは、登録されている全員を友だちとして表示する）
        model.addAttribute("friends", users.findByIdNotOrderByIdAsc(userId));
        // 下のメニューで「ホーム」を選択中の色にするための目印
        model.addAttribute("active", "home");
        return "index";
    }
}
