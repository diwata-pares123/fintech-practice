package com.rey.payment.controller;

import com.rey.payment.dto.TransactionRequest;
import com.rey.payment.service.PaymentOrchestratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final PaymentOrchestratorService orchestratorService;

    public TransactionController(PaymentOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping("/pay")
    public ResponseEntity<String> processPayment(
            @RequestBody TransactionRequest request,
            @RequestHeader(value = "Authorization", required = true) String userToken) {
        
        String result = orchestratorService.executePaymentSaga(request, userToken);
        return ResponseEntity.ok(result);
    }
}