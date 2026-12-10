package com.example.messageapp;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// 友だち関係のテーブル（friendships）
// 1行 = 「user が friend を友だちに追加した」という記録
//   例）学生1が学生2を追加 → user=学生1, friend=学生2 の1行
// LINEと同じく、追加は片方向。学生1の一覧には学生2が出るが、学生2の一覧には（学生2が追加するまで）出ない
@Entity
@Table(name = "friendships",
       // 同じ人を2回追加できないように、(user, friend) の組み合わせを重複禁止にする
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "friend_id"}))
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 追加した人（自分）。@ManyToOne … 1人の利用者が、たくさんの友だち関係を持てる
    @ManyToOne(optional = false)
    private User user;

    // 追加された人（友だち）
    @ManyToOne(optional = false)
    private User friend;

    // 追加した日時（通知画面に「いつ追加されたか」を出すため）
    // この列を足す前に追加した友だちは、日時が空（null）のまま
    private LocalDateTime createdAt;

    protected Friendship() {
        // JPA（データベースから読み込むとき）用
    }

    public Friendship(User user, User friend) {
        this.user = user;
        this.friend = friend;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public User getFriend() {
        return friend;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
