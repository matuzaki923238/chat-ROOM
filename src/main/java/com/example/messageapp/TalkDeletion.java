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

// トーク削除の記録（talk_deletions）
// 1行 = 「user が、partner とのトークを、deletedAt に削除した」
// メッセージそのものは消さない。deletedAt より前のメッセージを、user の画面にだけ出さないようにする
// （LINEと同じく、自分の画面から消えるだけで、相手の画面には残る）
@Entity
@Table(name = "talk_deletions",
       // 同じ相手とのトークの記録は1人につき1行。もう一度削除したら日時を新しくする
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "partner_id"}))
public class TalkDeletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 削除した人（自分）
    @ManyToOne(optional = false)
    private User user;

    // トークの相手
    @ManyToOne(optional = false)
    private User partner;

    // 削除した日時。これより前のメッセージは、自分には表示しない
    @Column(nullable = false)
    private LocalDateTime deletedAt;

    protected TalkDeletion() {
        // JPA（データベースから読み込むとき）用
    }

    public TalkDeletion(User user, User partner) {
        this.user = user;
        this.partner = partner;
        this.deletedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public User getPartner() {
        return partner;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    // もう一度削除したときは、日時だけ今に更新する
    public void renew() {
        this.deletedAt = LocalDateTime.now();
    }
}
