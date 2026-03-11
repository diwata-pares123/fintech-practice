package com.rey.wallet.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    private UUID merchantId;
    private BigDecimal balance;

    public Wallet() {}

    public Wallet(UUID merchantId, BigDecimal balance) {
        this.merchantId = merchantId;
        this.balance = balance;
    }

    public UUID getId() { return id; }
    public UUID getMerchantId() { return merchantId; }
    public BigDecimal getBalance() { return balance; }
    
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}