package com.example.nfc_payment_back.dto; // このパッケージ名が正しいか

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CardRegisterInitiateRequest {

    @NotBlank(message = "カード名は必須です")
    private String cardName;

    @NotBlank(message = "メールアドレスは必須です")
    @Email(message = "有効なメールアドレスを入力してください")
    private String email;

    @NotNull(message = "利用規約への同意が必要です")
    private Boolean agreedToTerms;

    // コンストラクタ
    public CardRegisterInitiateRequest() {}

    public CardRegisterInitiateRequest(String cardName, String email, Boolean agreedToTerms) {
        this.cardName = cardName;
        this.email = email;
        this.agreedToTerms = agreedToTerms;
    }

    // ゲッターとセッター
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

    public Boolean getAgreedToTerms() {
        return agreedToTerms;
    }

    public void setAgreedToTerms(Boolean agreedToTerms) {
        this.agreedToTerms = agreedToTerms;
    }
}