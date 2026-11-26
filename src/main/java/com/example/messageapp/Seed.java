package com.example.messageapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 部品2：ハッシュと初期データ（Railsの has_secure_password と seeds.rb）
// アプリの起動時に1回だけ動き、テスト用の利用者を登録する
@Component
public class Seed implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public Seed(UserRepository users) {
        this.users = users;
    }

    @Override
    public void run(String... args) {
        // テスト用の利用者を3人登録する（2人目・3人目はホーム画面の「友だち」に出す用）
        // パスワードは全員 "password"
        createIfMissing("学生1", "student1@example.com");
        createIfMissing("学生2", "student2@example.com");
        createIfMissing("学生3", "student3@example.com");
    }

    private void createIfMissing(String name, String email) {
        // すでに登録済みなら何もしない（起動するたびに増えないようにする）
        if (users.findByEmail(email).isEmpty()) {
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            // encoder.encode がハッシュ化。"password" という文字はそのまま保存しない
            u.setPasswordDigest(encoder.encode("password"));
            users.save(u);
        }
    }
}
