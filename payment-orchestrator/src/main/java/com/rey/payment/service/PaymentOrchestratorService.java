package com.rey.payment.service;

import com.rey.payment.domain.Transaction;
import com.rey.payment.dto.TransactionRequest;
import com.rey.payment.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PaymentOrchestratorService {

    // W4: M1 - Structured Logging
    private static final Logger log = LoggerFactory.getLogger(PaymentOrchestratorService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final TransactionRepository transactionRepository;
    private final RabbitTemplate rabbitTemplate;

    private static final String MERCHANT_SERVICE_URL = "http://localhost:8080/api/v1/merchants/";
    private static final String WALLET_SERVICE_URL = "http://localhost:8081/api/v1/wallets/";
    private static final String INTERNAL_SECRET = "super-secret-key-123";

    public PaymentOrchestratorService(TransactionRepository transactionRepository, RabbitTemplate rabbitTemplate) {
        this.transactionRepository = transactionRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    // W1: M1 - Async Execution (Runs on a separate thread pool)
    // W1: M4 - Retry Strategy (Retries 3 times, waiting 2 seconds between if it hits a connection error)
    @Async
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void executePaymentSaga(TransactionRequest request, String userToken, String idempotencyKey) {
        
        // W1: M5 - Idempotency Check (If user double-clicks, we ignore the second click)
        Optional<Transaction> existingTx = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTx.isPresent()) {
            log.warn("⚠️ Idempotency hit! Payment already processed for key: {}", idempotencyKey);
            return;
        }

        // W1: M3 - State Machine initialization (PENDING)
        Transaction transaction = new Transaction(
            idempotencyKey, request.getBuyerId(), request.getMerchantId(), request.getAmount(), "PENDING"
        );
        transaction = transactionRepository.save(transaction);

        log.info("🚀 [Orchestrator] Starting Payment Saga async job for TX ID: {}", transaction.getId());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", userToken);
        headers.set("X-Internal-Service-Key", INTERNAL_SECRET);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            log.info("🔍 [Orchestrator] Step 1: Validating Merchant...");
            restTemplate.exchange(MERCHANT_SERVICE_URL + request.getMerchantId(), HttpMethod.GET, null, String.class);

            log.info("💸 [Orchestrator] Step 2: Deducting from Buyer...");
            restTemplate.exchange(WALLET_SERVICE_URL + request.getBuyerId() + "/deduct?amount=" + request.getAmount(), HttpMethod.POST, entity, String.class);

            // --- FAKE SAGA CRASH SIMULATION ---
            if (request.getAmount().compareTo(new BigDecimal("999")) == 0) {
                log.error("💥 [Orchestrator] SIMULATED CRASH: Network connection to Wallet Service lost!");
                throw new RuntimeException("Simulated Network Timeout!");
            }

            // W2: M1 - Messaging Integration instead of Sync REST Call!
            // Instead of telling the wallet to credit directly via HTTP, we PUBLISH an event to RabbitMQ
            log.info("📬 [Orchestrator] Step 3: Publishing PaymentSettledEvent to RabbitMQ...");
            String eventMessage = String.format("{\"merchantId\":\"%s\", \"amount\":%s}", request.getMerchantId(), request.getAmount());
            rabbitTemplate.convertAndSend("payment.exchange", "payment.settled", eventMessage);

            // W1: M3 - State Machine Update (SUCCESS)
            transaction.setStatus("SUCCESS");
            transactionRepository.save(transaction);
            log.info("✅ SAGA SUCCESS: Payment completed and event published.");

        } catch (Exception e) {
            log.error("❌ [Orchestrator] SAGA FAILED: {}. EXECUTING ROLLBACK...", e.getMessage());
            
            // ROLLBACK: Refund the Buyer
            try {
                restTemplate.exchange(WALLET_SERVICE_URL + request.getBuyerId() + "/add?amount=" + request.getAmount(), HttpMethod.POST, entity, String.class);
                log.info("🔙 SAGA ROLLED BACK: Buyer has been refunded.");
            } catch (Exception rollbackEx) {
                log.error("🚨 CRITICAL: Rollback failed! Manual intervention required.");
            }

            // W1: M3 - State Machine Update (FAILED)
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);
        }
    }
}