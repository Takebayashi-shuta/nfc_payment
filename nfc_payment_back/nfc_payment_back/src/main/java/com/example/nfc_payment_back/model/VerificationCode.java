package com.example.nfc_payment_back.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class VerificationCode {

    @Id // 主キー
    private String email; // 認証対象のメールアドレスを主キーとする

    @Column(nullable = false)
    private String code; // 送信された認証コード

    @Column(nullable = false)
    private LocalDateTime createdAt; // コード生成日時

    @Column(nullable = false)
    private LocalDateTime expiresAt; // コード有効期限

    // コンストラクタ
    public VerificationCode() {
    }

    public VerificationCode(String email, String code, LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.email = email;
        this.code = code;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    // ゲッターとセッター
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}