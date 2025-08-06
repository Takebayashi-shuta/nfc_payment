package com.example.nfc_payment_back.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nfc_payment_back.model.RegistrationSession;

public interface RegistrationSessionRepository extends JpaRepository<RegistrationSession, String> {
    Optional<RegistrationSession> findFirstByStatusOrderByCreatedAtAsc(String status);
}