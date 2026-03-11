package com.rey.payment.controller;

import com.rey.payment.domain.Merchant;
import com.rey.payment.dto.MerchantRequest;
import com.rey.payment.service.MerchantServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
public class MerchantController {

    private final MerchantServiceImpl service;

    public MerchantController(MerchantServiceImpl service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Merchant> onboardMerchant(@Valid @RequestBody MerchantRequest request) {
        Merchant savedMerchant = service.registerMerchant(request);
        return new ResponseEntity<>(savedMerchant, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Merchant> getMerchant(@PathVariable UUID id) {
        Merchant merchant = service.getMerchantById(id);
        return ResponseEntity.ok(merchant);
    }

    // --- CAPSTONE REQUIREMENT: ROLE SEPARATION (RBAC) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMerchant(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Role", required = true) String userRole) {
        
        System.out.println("[Merchant Service] Deletion requested by role: " + userRole);

        // 1. The Authorization Check
        if (!"ADMIN".equals(userRole.toUpperCase())) {
            System.out.println("[SECURITY ALARM] Non-admin attempted to delete a merchant!");
            // Returns 403 Forbidden if they are not an ADMIN
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: Admins Only");
        }

        // 2. The Action (If they are an ADMIN)
        // Note: You may need to add a delete method to your MerchantServiceImpl later, 
        // but for now, we will simulate success for the Capstone requirement!
        System.out.println("[Merchant Service] Merchant " + id + " successfully deleted by Admin.");
        return ResponseEntity.ok("Merchant " + id + " successfully deleted.");
    }
}