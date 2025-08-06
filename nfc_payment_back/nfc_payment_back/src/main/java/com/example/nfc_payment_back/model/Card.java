package com.example.nfc_payment_back.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String uid; // NFCカードのUID

    @Column(nullable = false) // 残高は必須
    private BigDecimal balance; // カード残高

    @Column(nullable = false) // カード名も必須とします
    private String cardName; // カードのメモやニックネーム

    @Column(nullable = false) // メールアドレスも必須とします
    private String email; // 関連付けられたメールアドレス

    @Column(nullable = false) // 作成日時も必須
    private LocalDateTime createdAt; // 作成日時

    // コンストラクタ
    public Card() {
        this.createdAt = LocalDateTime.now(); // デフォルトコンストラクタで作成日時を自動設定
    }

    public Card(String uid, BigDecimal balance, String cardName, String email) {
        this.uid = uid;
        this.balance = balance;
        this.cardName = cardName;
        this.email = email;
        this.createdAt = LocalDateTime.now(); // カスタムコンストラクタでも作成日時を自動設定
    }

    // ゲッターとセッター
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Card{" +
               "id=" + id +
               ", uid='" + uid + '\'' +
               ", balance=" + balance +
               ", cardName='" + cardName + '\'' +
               ", email='" + email + '\'' +
               ", createdAt=" + createdAt +
               '}';
    }
}