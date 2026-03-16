# End-to-End eCommerce Target Architecture

Date: 2026-03-13

## 1. Minimum Viable End-to-End eCommerce

### Services (exact)
- `storefront-ui` (React): product listing, cart, checkout, order history.
- `api-gateway` (Node.js or Spring Cloud Gateway): auth, routing, rate limit.
- `identity-service` (Java/Spring): customer auth, JWT, roles.
- `catalog-service` (Java/Spring): product catalog, pricing snapshots.
- `cart-service` (Node.js): short-lived cart/session state.
- `checkout-service` (Java/Spring): order placement orchestration, order intent.
- `payment-webhook-service` (existing `webhook-service`): gateway events -> Kafka.
- `reconciliation-service` (existing): idempotency + three-way reconciliation + audit.
- `notification-service` (Node.js/Lambda): email/SMS after settlement.
- `ledger-service` (Java/Spring): accounting postings and ledger status updates.

### Kafka topics (exact)
- `checkout-requested` (key=`orderId`)
- `payment-events` (existing, key=`orderId`)
- `payment-events-retry` (existing)
- `payment-events-dlq` (existing)
- `order-confirmed` (key=`orderId`)
- `order-failed` (key=`orderId`)
- `refund-requested` (key=`orderId`)
- `refund-completed` (key=`orderId`)
- `reconciliation-decisions` (key=`orderId`)
- `audit-events` (optional fanout for SIEM)

### Event schemas (JSON contract v1)

`payment-events`
```json
{
  "eventVersion": "1.0",
  "provider": "STRIPE",
  "providerEventId": "evt_10001",
  "transactionId": "txn_10001",
  "orderId": "order-10001",
  "status": "SUCCEEDED",
  "currency": "USD",
  "amount": 1499,
  "eventTimestamp": "2026-03-13T10:30:00Z",
  "receivedAt": "2026-03-13T10:30:02Z"
}
```

`reconciliation-decisions`
```json
{
  "eventVersion": "1.0",
  "providerEventId": "evt_10001",
  "orderId": "order-10001",
  "transactionId": "txn_10001",
  "decision": "SETTLED",
  "reason": "Three-way reconciliation matched",
  "decidedAt": "2026-03-13T10:30:04Z"
}
```

`order-confirmed`
```json
{
  "eventVersion": "1.0",
  "orderId": "order-10001",
  "customerId": "cust-3001",
  "paymentStatus": "SETTLED",
  "fulfillmentStatus": "READY",
  "confirmedAt": "2026-03-13T10:30:05Z"
}
```

### Ownership boundaries (team model)
- Payments Platform Team:
  - Owns `webhook-service`, `reconciliation-service`, `ledger-service`.
  - Owns topics: `payment-events*`, `reconciliation-decisions`, `refund-*`.
- Commerce Core Team:
  - Owns `catalog-service`, `cart-service`, `checkout-service`, order state machine.
  - Owns topics: `checkout-requested`, `order-confirmed`, `order-failed`.
- Customer Experience Team:
  - Owns `storefront-ui`, BFF endpoint contracts.
- Platform/SRE Team:
  - Owns Kafka cluster/MSK, CI/CD, observability, secrets, IaC.

## 2. Production Hardening

### Reliability and consistency
- Use outbox/inbox pattern for DB->Kafka publishing in order/checkout services.
- Enforce idempotency keys for all externally-triggered events.
- Add per-topic retry policy with exponential backoff and DLQ replay tooling.
- Add schema registry compatibility checks (backward compatible policy).
- Add saga/state-machine for order lifecycle and compensating actions.

### Security
- Validate Stripe/PayPal webhook signatures (`HMAC`/provider certs).
- Encrypt data in transit (TLS) and at rest.
- Use IAM roles and short-lived credentials only.
- Enforce PII redaction in logs and ES indexes.

### Observability
- Standard correlation IDs: `traceId`, `orderId`, `providerEventId`.
- Metrics: lag per partition, retries, DLQ rate, reconciliation latency.
- Alerts: spike in `FAILED`/`ORPHANED`, consumer lag, webhook error ratio.
- **Kafka UI** (`provectuslabs/kafka-ui`): browser-based topic browser, consumer-group lag monitor, and message inspector. Running locally on port `8089`. In production, deploy behind an internal VPN/SSO-protected endpoint — never expose it publicly.
- **Kibana** (`http://localhost:5601`): search and visualise reconciliation decisions stored in Elasticsearch.

### Data governance
- Retention policy per topic and per index.
- Immutable audit log with append-only permissions.
- Daily reconciliation reports and compliance exports.

## 3. AWS Deployment Blueprint

### Compute
- Java services: ECS Fargate or EKS.
- Webhook edge adapter and notifications: AWS Lambda.
- Frontend React: Netlify (or S3 + CloudFront if centralized on AWS).

### Data and streaming
- Kafka: AWS MSK (3 brokers minimum across AZs).
- Redis idempotency: ElastiCache Redis.
- Orders/payments DB: RDS MySQL or Aurora MySQL.
- Audit relational store: RDS PostgreSQL (or keep single-engine if simplified).
- Search/analytics: Amazon OpenSearch Service.
- Kafka UI equivalent on AWS: deploy `kafka-ui` as an ECS Fargate task in a **private subnet**, accessible only via AWS SSO/VPN or AWS Systems Manager Session Manager. Never route it through the public ALB.

### Network and security
- VPC with private subnets for services and data stores.
- API Gateway + WAF for public entry.
- Secrets Manager + KMS for credentials and encryption keys.
- IAM least privilege for each service identity.

### CI/CD and operations
- IaC with Terraform/CDK.
- Blue/green deploys for services.
- Canary deploy for webhook path.
- Automated DR runbooks and backup restore tests.

## 4. Current Workspace Mapping

What exists now:
- `webhook-service` (producer) and `reconciliation-service` (consumer + idempotency + audit).
- Node.js microservices: `payment-service` (:8000), `order-service`, `email-service`, `analytic-service` — full event chain `payment-successful` → `order-successful` → `email-successful`.
- React storefront at `services/client/` (:3000) with a working Checkout button.
- Kafka/Redis/Postgres/Elasticsearch/Kibana via `docker-compose.yml`.
- **Kafka UI** at `http://localhost:8089` — browse topics, inspect messages, monitor consumer-group lag in real time.
- Dashboard UI at `dashboard/` (:8080) — checkout simulator + reconciliation board + links to all services.

What is still needed for full eCommerce:
- Catalog, cart, checkout/order orchestration, auth, notification, fulfillment integration.
- Real Stripe/PayPal verification client and webhook signature validation.
- Cloud deployment and operations implementation.
