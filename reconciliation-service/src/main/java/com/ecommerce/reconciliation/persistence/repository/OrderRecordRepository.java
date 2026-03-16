package com.ecommerce.reconciliation.persistence.repository;

import com.ecommerce.reconciliation.persistence.entity.OrderRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRecordRepository extends JpaRepository<OrderRecordEntity, Long> {

    Optional<OrderRecordEntity> findByOrderId(String orderId);
}
