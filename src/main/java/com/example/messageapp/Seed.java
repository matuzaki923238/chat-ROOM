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
        // テスト用の利用者を3人登録する（2人目・3人目は友だち追加を試す用）
        // パスワードは実際に使うものに近づけ、8文字以上で大文字・小文字・数字・記号を混ぜている
        //   メールアドレス student1@example.com ／ パスワード Student1Pass!（2人目・3人目は数字だけ違う）
        createIfMissing("学生1", "student1@example.com", "Student1Pass!");
        createIfMissing("学生2", "student2@example.com", "Student2Pass!");
        createIfMissing("学生3", "student3@example.com", "Student3Pass!");
    }

    private void createIfMissing(String name, String email, String password) {
        // すでに登録済みなら何もしない（起動するたびに増えないようにする）
        if (users.findByEmail(email).isEmpty()) {
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            // encoder.encode がハッシュ化。パスワードの文字はそのまま保存しない
            u.setPasswordDigest(encoder.encode(password));
            users.save(u);
        }
    }
}
