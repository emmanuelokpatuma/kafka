package com.ecommerce.reconciliation.service;

import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class RetryPublisher {

    private static final Logger log = LoggerFactory.getLogger(RetryPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topic.payment-events-retry}")
    private String retryTopic;

    @Value("${app.kafka.topic.payment-events-dlq}")
    private String dlqTopic;

    public RetryPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishRetry(String key, String payload, int retryCount) {
        var record = new org.apache.kafka.clients.producer.ProducerRecord<>(retryTopic, key, payload);
        record.headers().add(new RecordHeader("x-retry-count", String.valueOf(retryCount).getBytes(StandardCharsets.UTF_8)));
        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish retry for key={} retryCount={}", key, retryCount, ex);
                return;
            }
            log.warn("Published retry for key={} retryCount={} partition={} offset={}",
                    key,
                    retryCount,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        });
    }

    public void publishDlq(String key, String payload, String reason) {
        var record = new org.apache.kafka.clients.producer.ProducerRecord<>(dlqTopic, key, payload);
        record.headers().add(new RecordHeader("x-failure-reason", reason.getBytes(StandardCharsets.UTF_8)));
        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish DLQ for key={}", key, ex);
                return;
            }
            log.error("Published DLQ for key={} partition={} offset={}",
                    key,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        });
    }
}
