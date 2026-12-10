package com.example.messageapp;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// メッセージのテーブルを検索・保存する窓口
// 条件が複雑なものは、メソッド名ではなく @Query で検索の文（JPQL：SQLに似た書き方）を直接書く
public interface MessageRepository extends JpaRepository<Message, Long> {

    // 2人の間のトーク（AがBに送ったもの ＋ BがAに送ったもの）を、古い順に取り出す
    @Query("""
            select m from Message m
            where (m.sender.id = :a and m.receiver.id = :b)
               or (m.sender.id = :b and m.receiver.id = :a)
            order by m.createdAt asc, m.id asc
            """)
    List<Message> findConversation(@Param("a") Long a, @Param("b") Long b);

    // 自分にメッセージを送ってきた人（友だちに追加していなくても、トーク一覧に出すため）
    @Query("select distinct m.sender from Message m where m.receiver.id = :me")
    List<User> findSendersTo(@Param("me") Long me);
}
