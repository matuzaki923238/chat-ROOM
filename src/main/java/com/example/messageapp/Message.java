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
}
