# Payment Reconciliation Platform (Kafka Starter)

This project provides a production-style starter for event-driven payment reconciliation in high-volume eCommerce systems.

## Architecture

1. `webhook-service` receives payment gateway webhooks (Stripe/PayPal style).
2. It publishes normalized events to Kafka topic `payment-events`.
3. `reconciliation-service` consumes events as a Kafka consumer group.
4. It runs idempotency checks in Redis and three-way reconciliation against:
   - gateway verification response,
   - internal order records,
   - accounting ledger records.
5. It writes immutable audit logs in Postgres and (optionally) indexes outcomes in Elasticsearch.

## Stack

- Java 21, Spring Boot 3
- Apache Kafka (KRaft mode via Bitnami image)
- Redis (idempotency keys)
- Postgres (orders, ledger, audit logs)
- Elasticsearch + Kibana (analytics)

## Quick Start

### 1. Start infrastructure

```bash
docker compose up -d
```

### 2. Build both services

```bash
mvn clean package
```

### 3. Run services (two terminals)

```bash
mvn -pl webhook-service spring-boot:run
mvn -pl reconciliation-service spring-boot:run
```

### 4. Send a webhook event

```bash
curl -X POST http://localhost:8081/api/webhooks/payments \
  -H "Content-Type: application/json" \
  -d '{
    "provider": "STRIPE",
    "providerEventId": "evt_10001",
    "transactionId": "txn_10001",
    "orderId": "order-10001",
    "status": "SUCCEEDED",
    "currency": "USD",
    "amount": 1499,
    "eventTimestamp": "2026-03-13T10:30:00Z"
  }'
```

### 5. Verify outputs

- Reconciliation service logs decision (`SETTLED`, `PENDING`, `FAILED`, `ORPHANED`)
- Postgres table `audit_log` receives immutable entries
- Elasticsearch index `payment-reconciliation-audit` receives analytics docs

## Topic and partitioning

- Topic: `payment-events`
- Default partitions: `6`
- Keying strategy: `orderId`
  - Keeps order-specific events in same partition for ordered processing
  - Enables parallelism across many orders

## Scale consumer group

Run multiple reconciliation instances to increase throughput. Kafka will rebalance partitions across instances.

## Important notes for production

- Add webhook signature validation (HMAC/JWT) in `webhook-service`
- Use outbox pattern for producer reliability when sourcing events from DB writes
- Use schema registry (Avro/Protobuf) for strict event contracts
- Configure retries, DLQ topic, and backoff policies
- Harden Elasticsearch and Postgres auth/TLS

## Where The eCommerce UI Is

- Unified UI: `http://localhost:8080`
  - Checkout simulator publishes events to webhook service (`:8081`)
  - Reconciliation board reads summary/audit from reconciliation service (`:8082`)

## Reference Docs Added

- `docs/runbook-and-ports.md`
- `docs/ecommerce-target-architecture.md`
- `docs/file-by-file-explanation-2026-03-13.md`
