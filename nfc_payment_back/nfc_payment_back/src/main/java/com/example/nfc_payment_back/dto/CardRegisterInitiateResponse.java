package com.example.nfc_payment_back.dto;

public class CardRegisterInitiateResponse {
    private String registrationId;
    private String status;
    private String message;

    // コンストラクタ
    public CardRegisterInitiateResponse() {}

    public CardRegisterInitiateResponse(String registrationId, String status, String message) {
        this.registrationId = registrationId;
        this.status = status;
        this.message = message;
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

    // セッター
    public void setRegistrationId(String registrationId) { this.registrationId = registrationId; }
    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
}