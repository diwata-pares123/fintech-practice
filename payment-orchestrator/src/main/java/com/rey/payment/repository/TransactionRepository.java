package com.rey.payment.repository;

import com.rey.payment.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    // W1: M5 - We will use this to check if a request was already processed!
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}