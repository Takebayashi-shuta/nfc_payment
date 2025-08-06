// src/main/java/com/example/nfc_payment_back/model/Transaction.java
package com.example.nfc_payment_back.model;

import java.math.BigDecimal;
import java.time.LocalDateTime; // Lombokを使用する場合

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String transactionId;

    @Column(nullable = true)
    private String cardUid;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime transactionDate;

    @Column(nullable = false)
    private String status; // "PENDING", "CARD_SCANNED", "SUCCESS", "FAILED"

    @PrePersist
    protected void onCreate() {
        this.transactionDate = LocalDateTime.now();
    }
}