package com.example.nfc_payment_back.dto; // 正しいパッケージ名

import jakarta.validation.constraints.NotBlank;

public class CardRegisterScannedRequest {

    @NotBlank(message = "登録IDは必須です")
    private String registrationId;

    @NotBlank(message = "UIDは必須です")
    private String uid;

    // コンストラクタ
    public CardRegisterScannedRequest() {}

    public CardRegisterScannedRequest(String registrationId, String uid) {
        this.registrationId = registrationId;
        this.uid = uid;
    }

    // ゲッターとセッター
    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
}