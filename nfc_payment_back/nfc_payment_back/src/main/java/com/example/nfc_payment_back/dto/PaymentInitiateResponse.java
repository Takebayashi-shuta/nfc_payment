package com.example.nfc_payment_back.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentInitiateResponse {
    private String transactionId;
    private String status; // "PENDING"
    private String message;
}