package com.example.messageapp;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// 「どこまで読んだか」の記録（talk_reads）
// 1行 = 「user が、partner とのトークを、readAt に開いた（そこまで読んだ）」
// partner から来たメッセージのうち、readAt より後のものが「まだ読んでいない数」になる
@Entity
@Table(name = "talk_reads",
       // 同じ相手とのトークの記録は1人につき1行。開くたびに日時を新しくする
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "partner_id"}))
public class TalkRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 読んだ人（自分）
    @ManyToOne(optional = false)
    private User user;

    // トークの相手
    @ManyToOne(optional = false)
    private User partner;

    // 最後にトークを開いた日時
    @Column(nullable = false)
    private LocalDateTime readAt;

    protected TalkRead() {
        // JPA（データベースから読み込むとき）用
    }

    public TalkRead(User user, User partner) {
        this.user = user;
        this.partner = partner;
        this.readAt = LocalDateTime.now();
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    // もう一度開いたときは、日時だけ今に更新する
    public void renew() {
        this.readAt = LocalDateTime.now();
    }
}
