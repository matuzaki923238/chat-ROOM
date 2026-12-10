package com.example.messageapp;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// ログイン中のパスワード変更。「今のパスワード」を確かめてから、新しいパスワードに変える
//   GET  /profile/password … 入力画面
//   POST /profile/password … 変更する
// ログイン後の画面なので、守り（LoginInterceptor）が効く
@Controller
public class PasswordChangeController {

    private static final int MIN_LENGTH = 8; // 新しいパスワードの最低文字数

    private final UserRepository users;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public PasswordChangeController(UserRepository users) {
        this.users = users;
    }

    // 入力画面
    @GetMapping("/profile/password")
    public String edit() {
        return "profile/password";
    }

    // 変更ボタンが押されたとき
    @PostMapping("/profile/password")
    public String update(@SessionAttribute("userId") Long userId,
                         @RequestParam String currentPassword,
                         @RequestParam String password,
                         @RequestParam String passwordConfirmation,
                         Model model, RedirectAttributes redirect) {
        // ログイン中の本人だけを対象にする（番号は画面から受け取らず、セッションの userId を使う）
        User user = users.findById(userId).orElseThrow();

        // 入力のチェック。ダメなら同じ画面に戻してエラーを出す
        // （パスワードは入力欄に残さない。画面のHTMLにパスワードを書き出さないため）
        String error = null;
        if (!encoder.matches(currentPassword, user.getPasswordDigest())) {
            // 今のパスワードの確認。ログインしたまま席を離れたすきに、他人に変えられるのを防ぐ
            error = "今のパスワードが違います";
        } else if (password.length() < MIN_LENGTH) {
            error = "新しいパスワードは" + MIN_LENGTH + "文字以上にしてください";
        } else if (!password.equals(passwordConfirmation)) {
            error = "確認用のパスワードが一致しません";
        } else if (encoder.matches(password, user.getPasswordDigest())) {
            error = "今と同じパスワードです。別のパスワードにしてください";
        }
        if (error != null) {
            model.addAttribute("alert", error);
            return "profile/password";
        }

        // 新しいパスワードもハッシュにして保存する（ログイン機能と同じ BCrypt）
        user.setPasswordDigest(encoder.encode(password));
        users.save(user);

        redirect.addFlashAttribute("notice", "パスワードを変更しました");
        return "redirect:/";
    }
}
