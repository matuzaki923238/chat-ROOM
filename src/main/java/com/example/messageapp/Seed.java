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
        // 打ちやすいように短くしている。開発中だけのアカウントなので、本番では使わない
        //   メールアドレス 1@a ／ パスワード 1（2人目は 2@a ／ 2、3人目は 3@a ／ 3）
        createIfMissing("学生1", "1@a", "1");
        createIfMissing("学生2", "2@a", "2");
        createIfMissing("学生3", "3@a", "3");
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
