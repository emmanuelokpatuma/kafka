package com.ecommerce.reconciliation.api;

import com.ecommerce.reconciliation.persistence.entity.AuditLogEntity;
import com.ecommerce.reconciliation.persistence.repository.AuditLogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationQueryController {

    private final AuditLogRepository auditLogRepository;

    public ReconciliationQueryController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/audit")
    public List<AuditLogView> latestAuditLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(AuditLogView::from)
                .toList();
    }

    @GetMapping("/summary")
    public Map<String, Long> summaryByDecision() {
        return auditLogRepository.countByDecision().stream()
                .collect(java.util.stream.Collectors.toMap(
                        AuditLogRepository.DecisionCount::getDecision,
                        AuditLogRepository.DecisionCount::getTotal
                ));
    }

    public record AuditLogView(
            Long id,
            String providerEventId,
            String orderId,
            String transactionId,
            String decision,
            String reason,
            Instant createdAt
    ) {
        private static AuditLogView from(AuditLogEntity entity) {
            return new AuditLogView(
                    entity.getId(),
                    entity.getProviderEventId(),
                    entity.getOrderId(),
                    entity.getTransactionId(),
                    entity.getDecision(),
                    entity.getReason(),
                    entity.getCreatedAt()
            );
        }
    }
}
