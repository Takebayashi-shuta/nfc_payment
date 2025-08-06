package com.example.nfc_payment_back.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nfc_payment_back.model.Card;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByUid(String uid);
}