package com.ecommerce.reconciliation.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_record")
public class OrderRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private String orderId;

    @Column(name = "expected_transaction_id", nullable = false)
    private String expectedTransactionId;

    @Column(name = "expected_amount", nullable = false)
    private long expectedAmount;

    @Column(name = "expected_currency", nullable = false)
    private String expectedCurrency;

    @Column(name = "expected_status", nullable = false)
    private String expectedStatus;

    public Long getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getExpectedTransactionId() {
        return expectedTransactionId;
    }

    public long getExpectedAmount() {
        return expectedAmount;
    }

    public String getExpectedCurrency() {
        return expectedCurrency;
    }

    public String getExpectedStatus() {
        return expectedStatus;
    }
}
