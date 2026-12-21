package com.example.messageapp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    // from さんから to さんに来た、送信取消されていないメッセージのうち、いちばん新しいもの（通知画面）
    // メソッド名の意味：findFirst（1件だけ）By 送った人 And 受け取った人 And 取消日時が空 OrderBy 日時の新しい順
    Optional<Message> findFirstBySenderIdAndReceiverIdAndUnsentAtIsNullOrderByCreatedAtDescIdDesc(Long from, Long to);

    // まだ読んでいない数を数えるための検索（UnreadCounter で使う）
    // from さんから to さんに来た、送信取消されていないメッセージの数
    @Query("""
            select count(m) from Message m
            where m.sender.id = :from and m.receiver.id = :to and m.unsentAt is null
            """)
    long countReceived(@Param("from") Long from, @Param("to") Long to);

    // 上と同じで、since（読んだ日時）より後に来たものだけ
    @Query("""
            select count(m) from Message m
            where m.sender.id = :from and m.receiver.id = :to and m.unsentAt is null
              and m.createdAt > :since
            """)
    long countReceivedAfter(@Param("from") Long from, @Param("to") Long to,
                              @Param("since") LocalDateTime since);
}
