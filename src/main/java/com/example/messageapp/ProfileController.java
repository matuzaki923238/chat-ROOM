package com.example.messageapp;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// ユーザー名（表示名）の入力・変更。ログイン後の画面なので、守り（LoginInterceptor）が効く
@Controller
public class ProfileController {

    private static final int MAX_LENGTH = 20; // 名前の最大文字数

    private final UserRepository users;

    public ProfileController(UserRepository users) {
        this.users = users;
    }

    // 名前の入力画面。今の名前を入力欄に入れた状態で表示する（Railsの #edit）
    @GetMapping("/profile/edit")
    public String edit() {
        // 今の名前は CurrentUserAdvice の ${currentUser} から画面で取り出す
        return "profile/edit";
    }

    // 保存ボタンが押されたとき（Railsの #update）
    @PostMapping("/profile")
    public String update(@SessionAttribute("userId") Long userId,
                         @RequestParam String name,
                         Model model, RedirectAttributes redirect) {
        // 前後の空白を取り除く（空白だけの名前を防ぐ）
        String trimmed = name.strip();

        // 入力のチェック。ダメなら同じ画面に戻してエラーを出す
        String error = null;
        if (trimmed.isEmpty()) {
            error = "ユーザー名を入力してください";
        } else if (trimmed.length() > MAX_LENGTH) {
            error = "ユーザー名は" + MAX_LENGTH + "文字以内にしてください";
        }
        if (error != null) {
            model.addAttribute("alert", error);
            model.addAttribute("name", name); // 入力した文字を残す
            return "profile/edit";
        }

        // ログイン中の本人のデータだけを書き換える
        // （番号は画面から受け取らず、セッションの userId を使う。他人の名前を変えられないようにするため）
        User user = users.findById(userId).orElseThrow();
        user.setName(trimmed);
        users.save(user);

        redirect.addFlashAttribute("notice", "ユーザー名を「" + trimmed + "」にしました");
        return "redirect:/";
    }
}
