package com.example.nfc_payment_back.model; // パッケージ名を確認

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class RegistrationSession {

    @Id
    private String registrationId; // 一意の登録セッションID

    @Column(nullable = false)
    private String cardName; // ユーザーが入力したカード名

    @Column(nullable = false)
    private String email; // ユーザーが入力したメールアドレス

    @Column(nullable = false)
    private String status; // PENDING, SUCCESS, FAILED

    @Column(nullable = true) // NFCカードのUID (スキャン後に設定されるため、初期はNULLを許容)
    private String uid;

    @Column(nullable = false) // セッションの作成日時
    private LocalDateTime createdAt;

    @Column(nullable = false) // セッションの有効期限
    private LocalDateTime expiresAt;

    // コンストラクタ
    public RegistrationSession() {
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusMinutes(5);
    }

    public RegistrationSession(String registrationId, String cardName, String email, String status) {
        this.registrationId = registrationId;
        this.cardName = cardName;
        this.email = email;
        this.status = status;
        this.createdAt = LocalDateTime.now(); // 作成日時を自動設定
        this.expiresAt = this.createdAt.plusMinutes(5); // 例: セッションを5分で期限切れにする
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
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

    @Override
    public String toString() {
        return "RegistrationSession{" +
               "registrationId='" + registrationId + '\'' +
               ", cardName='" + cardName + '\'' +
               ", email='" + email + '\'' +
               ", status='" + status + '\'' +
               ", uid='" + uid + '\'' +
               ", createdAt=" + createdAt +
               ", expiresAt=" + expiresAt +
               '}';
    }
}