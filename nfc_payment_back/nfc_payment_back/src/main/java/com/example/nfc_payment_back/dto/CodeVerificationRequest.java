package com.example.nfc_payment_back.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CodeVerificationRequest {

    @NotBlank(message = "メールアドレスは必須です")
    @Email(message = "有効なメールアドレスを入力してください")
    private String email;

    @NotBlank(message = "認証コードは必須です")
    @Size(min = 6, max = 6, message = "認証コードは6桁の数字です") // 例: 6桁のコードを想定
    private String code;

    // コンストラクタ
    public CodeVerificationRequest() {}

    public CodeVerificationRequest(String email, String code) {
        this.email = email;
        this.code = code;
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
}