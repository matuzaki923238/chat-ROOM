package com.example.messageapp;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// トーク画面（仮）。下のメニューから移れるように、先に入口だけ作っておく
@Controller
public class TalkController {

    @GetMapping("/talk")
    public String index(Model model) {
        model.addAttribute("active", "talk"); // 下のメニューで「トーク」を選択中にする
        return "talk/index";
    }
}
