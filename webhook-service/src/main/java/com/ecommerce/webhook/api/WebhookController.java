package com.ecommerce.webhook.api;

import com.ecommerce.webhook.event.PaymentEvent;
import com.ecommerce.webhook.service.PaymentEventPublisher;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks/payments")
public class WebhookController {

    private final PaymentEventPublisher publisher;

    public WebhookController(PaymentEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> receivePaymentWebhook(@Valid @RequestBody PaymentWebhookRequest request) {
        PaymentEvent event = new PaymentEvent(
                request.provider(),
                request.providerEventId(),
                request.transactionId(),
                request.orderId(),
                request.status(),
                request.currency(),
                request.amount(),
                request.eventTimestamp(),
                Instant.now()
        );

        publisher.publish(event);
        return Map.of("status", "accepted", "providerEventId", request.providerEventId());
    }
}
