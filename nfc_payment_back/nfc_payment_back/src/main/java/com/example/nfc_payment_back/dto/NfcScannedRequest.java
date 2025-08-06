package com.example.nfc_payment_back.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NfcScannedRequest {
    @NotBlank(message = "トランザクションIDは必須です")
    private String transactionId;

    @NotBlank(message = "カードUIDは必須です")
    private String uid; // NFCリーダーから読み取ったUID
}