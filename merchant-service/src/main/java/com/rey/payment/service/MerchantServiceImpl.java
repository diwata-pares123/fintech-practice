package com.rey.payment.service;

import com.rey.payment.domain.Merchant;
import com.rey.payment.dto.MerchantRequest;
import com.rey.payment.exception.MerchantNotFoundException;
import com.rey.payment.repository.MerchantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MerchantServiceImpl {
    
    // W4: M1 - Structured Logging Setup
    private static final Logger log = LoggerFactory.getLogger(MerchantServiceImpl.class);
    
    private final MerchantRepository repository;

    public MerchantServiceImpl(MerchantRepository repository) {
        this.repository = repository;
    }

    public Merchant registerMerchant(MerchantRequest request) {
        Merchant merchant = new Merchant(
            request.getBusinessName(), 
            request.getEntityType(), 
            false
        );
        Merchant savedMerchant = repository.save(merchant);
        
        // Proper INFO logging
        log.info("✅ Merchant registered successfully with ID: {}", savedMerchant.getId());
        return savedMerchant;
    }

    // W3: M3 – Read-through cache
    @Cacheable(value = "merchants", key = "#id")
    public Merchant getMerchantById(UUID id) {
        // Proper WARN logging (using SLF4J placeholders)
        log.warn("⚠️ [DB HIT] Redis cache missed! Fetching Merchant ID: {} from PostgreSQL...", id);
        return repository.findById(id)
            .orElseThrow(() -> {
                log.error("❌ Merchant lookup failed for ID: {}", id);
                return new MerchantNotFoundException("Merchant not found with ID: " + id);
            });
    }

    // W3: M2 – Cache Invalidation
    @CacheEvict(value = "merchants", key = "#id")
    public Merchant verifyMerchant(UUID id) {
        // Proper INFO logging
        log.info("🧹 [CACHE WIPE] Merchant {} updated, deleting old data from Redis...", id);
        
        Merchant merchant = repository.findById(id)
            .orElseThrow(() -> new MerchantNotFoundException("Merchant not found with ID: " + id));
        
        merchant.setVerified(true);
        return repository.save(merchant);
    }
}