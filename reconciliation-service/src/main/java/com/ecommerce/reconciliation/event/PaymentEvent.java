package com.ecommerce.reconciliation.event;

import java.time.Instant;

public record PaymentEvent(
        String provider,
        String providerEventId,
        String transactionId,
        String orderId,
        String status,
        String currency,
        long amount,
        Instant eventTimestamp,
        Instant ingestedAt
) {
}
