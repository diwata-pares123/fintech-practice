package com.rey.wallet.event;

import java.math.BigDecimal;
import java.util.UUID;

// The Contract: This must exactly match what the Payment Orchestrator sends
public class PaymentSettledEvent {
    private UUID transactionId;
    private UUID merchantId;
    private BigDecimal amount;

    // Default constructor for JSON deserialization (Required by Jackson)
    public PaymentSettledEvent() {}

    public UUID getTransactionId() { return transactionId; }
    public void setTransactionId(UUID transactionId) { this.transactionId = transactionId; }

    public UUID getMerchantId() { return merchantId; }
    public void setMerchantId(UUID merchantId) { this.merchantId = merchantId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}