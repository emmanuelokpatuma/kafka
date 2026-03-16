package com.ecommerce.reconciliation.messaging;

import com.ecommerce.reconciliation.event.PaymentEvent;
import com.ecommerce.reconciliation.service.ReconciliationService;
import com.ecommerce.reconciliation.service.RetryPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);

    private final ObjectMapper objectMapper;
    private final ReconciliationService reconciliationService;
    private final RetryPublisher retryPublisher;

    @Value("${app.kafka.listener.max-retries:3}")
    private int maxRetries;

    public PaymentEventListener(ObjectMapper objectMapper,
                                ReconciliationService reconciliationService,
                                RetryPublisher retryPublisher) {
        this.objectMapper = objectMapper;
        this.reconciliationService = reconciliationService;
        this.retryPublisher = retryPublisher;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.payment-events}",
            containerFactory = "paymentEventsContainerFactory"
    )
    public void onMessage(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        int retryCount = readRetryCount(record);
        try {
            PaymentEvent event = objectMapper.readValue(record.value(), PaymentEvent.class);
            reconciliationService.reconcile(event);
            acknowledgment.acknowledge();
        } catch (JsonProcessingException ex) {
            log.error("Invalid event payload dropped at offset={} partition={} payload={}",
                    record.offset(), record.partition(), record.value(), ex);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            if (retryCount < maxRetries) {
                retryPublisher.publishRetry(record.key(), record.value(), retryCount + 1);
            } else {
                retryPublisher.publishDlq(record.key(), record.value(), ex.getClass().getSimpleName());
            }

            // Acknowledge only after handing event to retry or DLQ topic.
            acknowledgment.acknowledge();
            log.error("Failed to process record key={} offset={} partition={} retryCount={}",
                    record.key(), record.offset(), record.partition(), retryCount, ex);
        }
    }

    @KafkaListener(
            topics = "${app.kafka.topic.payment-events-retry}",
            containerFactory = "paymentEventsContainerFactory"
    )
    public void onRetryMessage(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        onMessage(record, acknowledgment);
    }

    private int readRetryCount(ConsumerRecord<String, String> record) {
        Header header = record.headers().lastHeader("x-retry-count");
        if (header == null) {
            return 0;
        }

        try {
            return Integer.parseInt(new String(header.value(), StandardCharsets.UTF_8));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
