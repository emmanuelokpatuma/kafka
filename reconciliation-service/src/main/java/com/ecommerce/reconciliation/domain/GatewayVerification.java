package com.ecommerce.reconciliation.domain;

public record GatewayVerification(
        String transactionId,
        String status,
        long amount,
        String currency
) {
}
