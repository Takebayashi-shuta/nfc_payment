package com.example.nfc_payment_back.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResultNotification {
    private String transactionId;
    private String status; // "CARD_SCANNED", "SUCCESS", "FAILED"
    private String message;
    private BigDecimal newBalance;
    private String cardUid; // 読み取られたカードUID
}