package com.rey.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class TransactionRequest {
    private UUID buyerId;
    private UUID merchantId;
    private BigDecimal amount;

    public UUID getBuyerId() { return buyerId; }
    public UUID getMerchantId() { return merchantId; }
    public BigDecimal getAmount() { return amount; }
}