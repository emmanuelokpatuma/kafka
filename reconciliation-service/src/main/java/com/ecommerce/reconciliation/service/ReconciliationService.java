package com.ecommerce.reconciliation.service;

import com.ecommerce.reconciliation.domain.GatewayVerification;
import com.ecommerce.reconciliation.domain.ReconciliationDecision;
import com.ecommerce.reconciliation.event.PaymentEvent;
import com.ecommerce.reconciliation.persistence.entity.AuditLogEntity;
import com.ecommerce.reconciliation.persistence.entity.LedgerEntryEntity;
import com.ecommerce.reconciliation.persistence.entity.OrderRecordEntity;
import com.ecommerce.reconciliation.persistence.repository.AuditLogRepository;
import com.ecommerce.reconciliation.persistence.repository.LedgerEntryRepository;
import com.ecommerce.reconciliation.persistence.repository.OrderRecordRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ReconciliationService {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);

    private final IdempotencyService idempotencyService;
    private final GatewayVerificationClient gatewayClient;
    private final OrderRecordRepository orderRecordRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditIndexer auditIndexer;
    private final ObjectMapper objectMapper;

    public ReconciliationService(IdempotencyService idempotencyService,
                                 GatewayVerificationClient gatewayClient,
                                 OrderRecordRepository orderRecordRepository,
                                 LedgerEntryRepository ledgerEntryRepository,
                                 AuditLogRepository auditLogRepository,
                                 AuditIndexer auditIndexer,
                                 ObjectMapper objectMapper) {
        this.idempotencyService = idempotencyService;
        this.gatewayClient = gatewayClient;
        this.orderRecordRepository = orderRecordRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.auditLogRepository = auditLogRepository;
        this.auditIndexer = auditIndexer;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void reconcile(PaymentEvent event) {
        if (!idempotencyService.acquireEventLock(event.providerEventId())) {
            log.info("Duplicate webhook dropped providerEventId={}", event.providerEventId());
            return;
        }

        GatewayVerification gateway = gatewayClient.verify(event);
        Optional<OrderRecordEntity> orderOpt = orderRecordRepository.findByOrderId(event.orderId());
        Optional<LedgerEntryEntity> ledgerOpt = ledgerEntryRepository
                .findTopByOrderIdAndTransactionIdOrderByIdDesc(event.orderId(), event.transactionId());

        ReconciliationOutcome outcome = evaluate(orderOpt, ledgerOpt, gateway);
        String payloadJson = payloadAsJson(event);

        auditLogRepository.save(AuditLogEntity.of(
                event.providerEventId(),
                event.orderId(),
                event.transactionId(),
                outcome.decision().name(),
                outcome.reason(),
                payloadJson
        ));
        auditIndexer.index(event, outcome.decision(), outcome.reason());

        log.info("Reconciled providerEventId={} orderId={} decision={} reason={}",
                event.providerEventId(), event.orderId(), outcome.decision(), outcome.reason());
    }

    private ReconciliationOutcome evaluate(Optional<OrderRecordEntity> orderOpt,
                                           Optional<LedgerEntryEntity> ledgerOpt,
                                           GatewayVerification gateway) {
        if (orderOpt.isEmpty()) {
            return new ReconciliationOutcome(ReconciliationDecision.ORPHANED, "Order record not found");
        }

        OrderRecordEntity order = orderOpt.get();
        if (!order.getExpectedTransactionId().equals(gateway.transactionId())) {
            return new ReconciliationOutcome(ReconciliationDecision.FAILED, "Transaction id mismatch");
        }
        if (order.getExpectedAmount() != gateway.amount()) {
            return new ReconciliationOutcome(ReconciliationDecision.FAILED, "Amount mismatch");
        }
        if (!order.getExpectedCurrency().equalsIgnoreCase(gateway.currency())) {
            return new ReconciliationOutcome(ReconciliationDecision.FAILED, "Currency mismatch");
        }
        if (!order.getExpectedStatus().equalsIgnoreCase(gateway.status())) {
            return new ReconciliationOutcome(ReconciliationDecision.FAILED, "Gateway status mismatch");
        }

        if (ledgerOpt.isEmpty()) {
            return new ReconciliationOutcome(ReconciliationDecision.PENDING, "Ledger entry not yet posted");
        }

        LedgerEntryEntity ledger = ledgerOpt.get();
        if (!"POSTED".equalsIgnoreCase(ledger.getLedgerStatus())) {
            return new ReconciliationOutcome(ReconciliationDecision.PENDING, "Ledger status not posted");
        }
        if (ledger.getAmount() != gateway.amount()) {
            return new ReconciliationOutcome(ReconciliationDecision.FAILED, "Ledger amount mismatch");
        }

        return new ReconciliationOutcome(ReconciliationDecision.SETTLED, "Three-way reconciliation matched");
    }

    private String payloadAsJson(PaymentEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            return "{\"serialization\":\"error\"}";
        }
    }

    private record ReconciliationOutcome(ReconciliationDecision decision, String reason) {
    }
}
