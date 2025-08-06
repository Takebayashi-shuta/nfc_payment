package com.example.nfc_reader_client.dto;

public class NfcScannedRequest {

    private String registrationId;
    private String uid;

    // コンストラクタ
    public NfcScannedRequest() {}

    public NfcScannedRequest(String registrationId, String uid) {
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