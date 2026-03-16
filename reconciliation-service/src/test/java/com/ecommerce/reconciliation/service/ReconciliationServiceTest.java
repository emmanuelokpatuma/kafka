package com.ecommerce.reconciliation.service;

import com.ecommerce.reconciliation.domain.GatewayVerification;
import com.ecommerce.reconciliation.event.PaymentEvent;
import com.ecommerce.reconciliation.persistence.entity.LedgerEntryEntity;
import com.ecommerce.reconciliation.persistence.entity.OrderRecordEntity;
import com.ecommerce.reconciliation.persistence.repository.AuditLogRepository;
import com.ecommerce.reconciliation.persistence.repository.LedgerEntryRepository;
import com.ecommerce.reconciliation.persistence.repository.OrderRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReconciliationServiceTest {

    @Mock
    private IdempotencyService idempotencyService;
    @Mock
    private GatewayVerificationClient gatewayVerificationClient;
    @Mock
    private OrderRecordRepository orderRecordRepository;
    @Mock
    private LedgerEntryRepository ledgerEntryRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private AuditIndexer auditIndexer;

        private ReconciliationService reconciliationService;

        @BeforeEach
        void setUp() {
        reconciliationService = new ReconciliationService(
            idempotencyService,
            gatewayVerificationClient,
            orderRecordRepository,
            ledgerEntryRepository,
            auditLogRepository,
            auditIndexer,
            new ObjectMapper()
        );
        }

    @Test
    void shouldWriteSettledAuditWhenAllThreeSourcesMatch() throws Exception {
        PaymentEvent event = event("evt_settled", "order-10001", "txn_10001", "SUCCEEDED", 1499L);
        when(idempotencyService.acquireEventLock("evt_settled")).thenReturn(true);
        when(gatewayVerificationClient.verify(event)).thenReturn(new GatewayVerification("txn_10001", "SUCCEEDED", 1499L, "USD"));
        when(orderRecordRepository.findByOrderId("order-10001")).thenReturn(Optional.of(order("order-10001", "txn_10001", 1499L, "USD", "SUCCEEDED")));
        when(ledgerEntryRepository.findTopByOrderIdAndTransactionIdOrderByIdDesc("order-10001", "txn_10001"))
                .thenReturn(Optional.of(ledger("order-10001", "txn_10001", 1499L, "USD", "POSTED")));

        reconciliationService.reconcile(event);

        ArgumentCaptor<com.ecommerce.reconciliation.persistence.entity.AuditLogEntity> captor =
                ArgumentCaptor.forClass(com.ecommerce.reconciliation.persistence.entity.AuditLogEntity.class);
        verify(auditLogRepository).save(captor.capture());
        assertThat(captor.getValue().getDecision()).isEqualTo("SETTLED");
        verify(auditIndexer).index(any(), any(), any());
    }

    @Test
    void shouldWriteOrphanedAuditWhenOrderIsMissing() {
        PaymentEvent event = event("evt_orphaned", "order-missing", "txn_999", "SUCCEEDED", 1499L);
        when(idempotencyService.acquireEventLock("evt_orphaned")).thenReturn(true);
        when(gatewayVerificationClient.verify(event)).thenReturn(new GatewayVerification("txn_999", "SUCCEEDED", 1499L, "USD"));
        when(orderRecordRepository.findByOrderId("order-missing")).thenReturn(Optional.empty());

        reconciliationService.reconcile(event);

        ArgumentCaptor<com.ecommerce.reconciliation.persistence.entity.AuditLogEntity> captor =
                ArgumentCaptor.forClass(com.ecommerce.reconciliation.persistence.entity.AuditLogEntity.class);
        verify(auditLogRepository).save(captor.capture());
        assertThat(captor.getValue().getDecision()).isEqualTo("ORPHANED");
    }

    private static PaymentEvent event(String providerEventId, String orderId, String txnId, String status, long amount) {
        return new PaymentEvent("STRIPE", providerEventId, txnId, orderId, status, "USD", amount, Instant.now(), Instant.now());
    }

    private static OrderRecordEntity order(String orderId, String txnId, long amount, String currency, String status) throws Exception {
        OrderRecordEntity entity = new OrderRecordEntity();
        set(entity, "orderId", orderId);
        set(entity, "expectedTransactionId", txnId);
        set(entity, "expectedAmount", amount);
        set(entity, "expectedCurrency", currency);
        set(entity, "expectedStatus", status);
        return entity;
    }

    private static LedgerEntryEntity ledger(String orderId, String txnId, long amount, String currency, String ledgerStatus) throws Exception {
        LedgerEntryEntity entity = new LedgerEntryEntity();
        set(entity, "orderId", orderId);
        set(entity, "transactionId", txnId);
        set(entity, "amount", amount);
        set(entity, "currency", currency);
        set(entity, "ledgerStatus", ledgerStatus);
        return entity;
    }

    private static void set(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
