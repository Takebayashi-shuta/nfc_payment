package com.example.nfc_payment_back.dto; // 正しいパッケージ名

import java.math.BigDecimal;

public class CardRegisterNotification {
    private String registrationId;
    private String status;
    private String message;
    private String cardUid;
    private String cardName;
    private String email;
    private BigDecimal newBalance;

    // コンストラクタ
    public CardRegisterNotification() {}

    public CardRegisterNotification(String registrationId, String status, String message, String cardUid, String cardName, String email, BigDecimal newBalance) {
        this.registrationId = registrationId;
        this.status = status;
        this.message = message;
        this.cardUid = cardUid;
        this.cardName = cardName;
        this.email = email;
        this.newBalance = newBalance;
    }

    // ゲッター
    public String getRegistrationId() {
        return registrationId;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getCardUid() {
        return cardUid;
    }

    public String getCardName() {
        return cardName;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    // セッター
    public void setRegistrationId(String registrationId) { this.registrationId = registrationId; }
    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
    public void setCardUid(String cardUid) { this.cardUid = cardUid; }
    public void setCardName(String cardName) { this.cardName = cardName; }
    public void setEmail(String email) { this.email = email; }
    public void setNewBalance(BigDecimal newBalance) { this.newBalance = newBalance; }
}