package com.rey.wallet.controller;

import com.rey.wallet.domain.Wallet;
import com.rey.wallet.repository.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final WalletRepository repository;
    private static final String INTERNAL_SECRET = "super-secret-key-123";

    public WalletController(WalletRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{merchantId}/balance")
    public ResponseEntity<?> getBalance(
            @PathVariable UUID merchantId,
            @RequestHeader(value = "X-User-Id", required = true) String requestUserId) {
        
        if (!merchantId.toString().equals(requestUserId)) {
            System.out.println("[SECURITY ALARM] User " + requestUserId + " tried to view wallet for " + merchantId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Zero-Trust Violation: You can only view your own wallet.");
        }

        Wallet wallet = repository.findByMerchantId(merchantId)
                .orElse(new Wallet(merchantId, BigDecimal.ZERO));
        return ResponseEntity.ok("Balance: $" + wallet.getBalance());
    }

    @PostMapping("/{merchantId}/deduct")
    public ResponseEntity<String> deductFunds(
            @PathVariable UUID merchantId,
            @RequestParam BigDecimal amount,
            @RequestHeader(value = "X-Internal-Service-Key", required = true) String serviceKey,
            @RequestHeader(value = "Authorization", required = false) String userToken) {
        
        if (!INTERNAL_SECRET.equals(serviceKey)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Service Key");
        System.out.println("[Wallet Service] Token Propagated: " + userToken);

        Wallet wallet = repository.findByMerchantId(merchantId).orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setBalance(wallet.getBalance().subtract(amount));
        repository.save(wallet);
        return ResponseEntity.ok("Deducted $" + amount);
    }

   @PostMapping("/{merchantId}/add")
    public ResponseEntity<String> addFunds(
            @PathVariable UUID merchantId,
            @RequestParam BigDecimal amount,
            @RequestHeader(value = "X-Internal-Service-Key", required = true) String serviceKey,
            @RequestHeader(value = "Authorization", required = false) String userToken) {
        
        if (!INTERNAL_SECRET.equals(serviceKey)) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Service Key");

        Wallet wallet = repository.findByMerchantId(merchantId).orElse(new Wallet(merchantId, BigDecimal.ZERO));
        wallet.setBalance(wallet.getBalance().add(amount));
        repository.save(wallet);
        return ResponseEntity.ok("Added $" + amount);
    }
}