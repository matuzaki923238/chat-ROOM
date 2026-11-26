package com.example.messageapp;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// 部品1：テーブルを検索・保存する窓口
// 中身を書かなくても、メソッド名から検索の処理が自動で作られる
public interface UserRepository extends JpaRepository<User, Long> {

    // Railsの User.find_by(email: ...) に当たる。見つからないときは空の Optional を返す
    Optional<User> findByEmail(String email);

    // 自分以外の利用者を、登録順に並べて取り出す（ホーム画面の友だち一覧に使う）
    // メソッド名の意味：find（探す）By Id Not（番号が〇〇ではない）OrderBy Id Asc（番号の小さい順）
    List<User> findByIdNotOrderByIdAsc(Long id);
}
