package com.ecommerce.webhook.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record PaymentWebhookRequest(
        @NotBlank String provider,
        @NotBlank String providerEventId,
        @NotBlank String transactionId,
        @NotBlank String orderId,
        @NotBlank String status,
        @NotBlank String currency,
        @NotNull Long amount,
        @NotNull Instant eventTimestamp
) {
}
