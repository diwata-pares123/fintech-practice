package com.rey.wallet.listener;

import com.rey.wallet.config.RabbitConfig;
import com.rey.wallet.event.PaymentSettledEvent;
import com.rey.wallet.service.WalletService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private final WalletService walletService;

    public PaymentEventListener(WalletService walletService) {
        this.walletService = walletService;
    }

    @RabbitListener(queues = RabbitConfig.PAYMENT_SETTLED_QUEUE)
    public void handlePaymentSettled(PaymentSettledEvent event) {
        System.out.println("📥 [RABBITMQ] Received Payment Settled Event for Txn: " + event.getTransactionId());
        
        // Call the reusable service logic
        walletService.addFunds(event.getMerchantId(), event.getAmount());
    }
}