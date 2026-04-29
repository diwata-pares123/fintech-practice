package com.rey.payment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String idempotencyKey; // W1: M5

    private UUID buyerId;
    private UUID merchantId;
    private BigDecimal amount;
    
    private String status; // W1: M3 (PENDING, SUCCESS, FAILED)

    public Transaction() {}

    public Transaction(String idempotencyKey, UUID buyerId, UUID merchantId, BigDecimal amount, String status) {
        this.idempotencyKey = idempotencyKey;
        this.buyerId = buyerId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.status = status;
    }

    // Setters for State Machine updates
    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }
    public UUID getId() { return id; }
}