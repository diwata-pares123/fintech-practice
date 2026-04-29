package com.rey.wallet.service;

import com.rey.wallet.domain.Wallet;
import com.rey.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository repository;

    public WalletService(WalletRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void addFunds(UUID merchantId, BigDecimal amount) {
        Wallet wallet = repository.findByMerchantId(merchantId)
                .orElse(new Wallet(merchantId, BigDecimal.ZERO));
        
        wallet.setBalance(wallet.getBalance().add(amount));
        repository.save(wallet);
        
        System.out.println("✅ Automatically added $" + amount + " to merchant " + merchantId);
    }
}