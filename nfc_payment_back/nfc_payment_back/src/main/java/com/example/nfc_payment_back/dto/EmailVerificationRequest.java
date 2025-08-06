package com.example.nfc_payment_back.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EmailVerificationRequest {

    @NotBlank(message = "メールアドレスは必須です")
    @Email(message = "有効なメールアドレスを入力してください")
    private String email;

    // コンストラクタ
    public EmailVerificationRequest() {}

    public EmailVerificationRequest(String email) {
        this.email = email;
    }

    // ゲッターとセッター
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}