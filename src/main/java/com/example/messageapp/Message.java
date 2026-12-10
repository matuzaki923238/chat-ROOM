package com.example.messageapp;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// メッセージのテーブル（messages）
// 1行 = 1つのメッセージ。「だれが（sender）」「だれに（receiver）」「何を（body）」「いつ（createdAt）」送ったか
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 送った人
    @ManyToOne(optional = false)
    private User sender;

    // 受け取った人
    @ManyToOne(optional = false)
    private User receiver;

    // 本文（最大1000文字）
    @Column(nullable = false, length = 1000)
    private String body;

    // 送った日時。画面では「12/10 10:30」のように表示する
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 送信を取り消した日時。取り消していなければ空（null）
    private LocalDateTime unsentAt;

    protected Message() {
        // JPA（データベースから読み込むとき）用
    }

    public Message(User sender, User receiver, String body) {
        this.sender = sender;
        this.receiver = receiver;
        this.body = body;
        this.createdAt = LocalDateTime.now(); // 保存する瞬間の日時を記録する
    }

    public Long getId() {
        return id;
    }

    public User getSender() {
        return sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUnsentAt() {
        return unsentAt;
    }

    // 送信を取り消したかどうか（画面では ${m.unsent} で使える）
    public boolean isUnsent() {
        return unsentAt != null;
    }

    // 送信を取り消す。行は残して「取り消した」印を付け、本文は空にする
    // （本文をデータベースに残さないので、取り消したメッセージはだれにも読めなくなる）
    public void unsend() {
        this.unsentAt = LocalDateTime.now();
        this.body = "";
    }
}
