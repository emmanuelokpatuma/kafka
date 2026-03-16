package com.ecommerce.reconciliation.persistence.repository;

import com.ecommerce.reconciliation.persistence.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

	List<AuditLogEntity> findTop100ByOrderByCreatedAtDesc();

	@Query("""
			select a.decision as decision, count(a) as total
			from AuditLogEntity a
			group by a.decision
			""")
	List<DecisionCount> countByDecision();

	interface DecisionCount {
		String getDecision();

		long getTotal();
	}
}
