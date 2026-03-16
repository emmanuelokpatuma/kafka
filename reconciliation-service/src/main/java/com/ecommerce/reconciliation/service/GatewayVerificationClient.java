package com.ecommerce.reconciliation.service;

import com.ecommerce.reconciliation.domain.GatewayVerification;
import com.ecommerce.reconciliation.event.PaymentEvent;
import org.springframework.stereotype.Component;

@Component
public class GatewayVerificationClient {

    public GatewayVerification verify(PaymentEvent event) {
        String normalizedStatus = event.status().toUpperCase();
        if (event.transactionId().startsWith("txn_fail_")) {
            normalizedStatus = "FAILED";
        }

        return new GatewayVerification(
                event.transactionId(),
                normalizedStatus,
                event.amount(),
                event.currency()
        );
    }
}
