package com.example.nfc_payment_back.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentInitiateRequest {
    @NotNull(message = "金額は必須です")
    @DecimalMin(value = "0.01", message = "金額は0より大きい値である必要があります")
    private BigDecimal amount;
}