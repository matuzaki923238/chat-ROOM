package com.example.messageapp;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// 友だち関係のテーブルを検索・保存する窓口
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    // 自分が追加した友だち関係を、追加した順に取り出す（ホーム画面の友だち一覧）
    List<Friendship> findByUserIdOrderByIdAsc(Long userId);

    // すでに友だちかどうか（同じ人を2回追加しないためのチェック）
    boolean existsByUserIdAndFriendId(Long userId, Long friendId);

    // 自分を友だちに追加した人の記録を、新しい順に取り出す（通知画面）
    List<Friendship> findByFriendIdOrderByIdDesc(Long friendId);
}
