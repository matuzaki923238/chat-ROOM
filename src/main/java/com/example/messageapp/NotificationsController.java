package com.example.messageapp;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// 通知画面（仮）。下のメニューから移れるように、先に入口だけ作っておく
@Controller
public class NotificationsController {

    @GetMapping("/notifications")
    public String index(Model model) {
        model.addAttribute("active", "notice"); // 下のメニューで「通知」を選択中にする
        return "notifications/index";
    }
}
