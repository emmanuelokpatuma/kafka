package com.ecommerce.reconciliation.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_log")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_event_id", nullable = false)
    private String providerEventId;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "transaction_id", nullable = false)
    private String transactionId;

    @Column(name = "decision", nullable = false)
    private String decision;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static AuditLogEntity of(String providerEventId,
                                    String orderId,
                                    String transactionId,
                                    String decision,
                                    String reason,
                                    String payloadJson) {
        AuditLogEntity entity = new AuditLogEntity();
        entity.providerEventId = providerEventId;
        entity.orderId = orderId;
        entity.transactionId = transactionId;
        entity.decision = decision;
        entity.reason = reason;
        entity.payloadJson = payloadJson;
        entity.createdAt = Instant.now();
        return entity;
    }

    public Long getId() {
        return id;
    }

    public String getProviderEventId() {
        return providerEventId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getDecision() {
        return decision;
    }

    public String getReason() {
        return reason;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
