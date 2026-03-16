package com.ecommerce.reconciliation.persistence.repository;

import com.ecommerce.reconciliation.persistence.entity.LedgerEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntryEntity, Long> {

    Optional<LedgerEntryEntity> findTopByOrderIdAndTransactionIdOrderByIdDesc(String orderId, String transactionId);
}
