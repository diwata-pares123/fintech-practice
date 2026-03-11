package com.rey.payment.service;

import com.rey.payment.dto.TransactionRequest;

import java.math.BigDecimal;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentOrchestratorService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String MERCHANT_SERVICE_URL = "http://localhost:8080/api/v1/merchants/";
    private static final String WALLET_SERVICE_URL = "http://localhost:8081/api/v1/wallets/";
    private static final String INTERNAL_SECRET = "super-secret-key-123";

    public String executePaymentSaga(TransactionRequest request, String userToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", userToken);
        headers.set("X-Internal-Service-Key", INTERNAL_SECRET);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        System.out.println("[Orchestrator] Starting Payment Saga...");

        try {
            System.out.println("[Orchestrator] Step 1: Validating Merchant...");
            restTemplate.exchange(MERCHANT_SERVICE_URL + request.getMerchantId(), HttpMethod.GET, null, String.class);

            System.out.println("[Orchestrator] Step 2: Deducting from Buyer...");
            restTemplate.exchange(WALLET_SERVICE_URL + request.getBuyerId() + "/deduct?amount=" + request.getAmount(), HttpMethod.POST, entity, String.class);

            // --- FAKE SAGA CRASH SIMULATION ---
            if (request.getAmount().compareTo(new BigDecimal("999")) == 0) {
                System.out.println("[Orchestrator] SIMULATED CRASH: Network connection to Wallet Service lost!");
                throw new RuntimeException("Simulated Network Timeout!");
            }

            System.out.println("[Orchestrator] Step 3: Crediting Merchant...");
            restTemplate.exchange(WALLET_SERVICE_URL + request.getMerchantId() + "/add?amount=" + request.getAmount(), HttpMethod.POST, entity, String.class);

            return "SAGA SUCCESS: Payment completed successfully.";

        } catch (Exception e) {
            System.out.println("[Orchestrator] SAGA FAILED at Step 3: " + e.getMessage());
            System.out.println("[Orchestrator] EXECUTING COMPENSATING TRANSACTION (Rollback)...");
            
            // ROLLBACK: Refund the Buyer
            restTemplate.exchange(WALLET_SERVICE_URL + request.getBuyerId() + "/add?amount=" + request.getAmount(), HttpMethod.POST, entity, String.class);
            
            return "SAGA FAILED & ROLLED BACK: Buyer has been refunded.";
        }
    }
}