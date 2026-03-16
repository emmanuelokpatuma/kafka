# Novice Step-By-Step Guide

Date: 2026-03-13

This guide explains what was created, why it was created, and how to run everything.

Note: I cannot share private internal reasoning word-for-word, but this document gives a complete step-by-step decision trail and implementation summary in plain language.

## 1. What You Asked For
- Install Maven and make the project build.
- Compare and match the `services` layout from the screenshot.
- Build end-to-end eCommerce flow plus Kafka flow and UI access.
- Provide a clear file-by-file explanation.

## 2. What Was Created And Why

### A. Existing Java reconciliation platform (already present in your repo)
- `webhook-service/`: receives payment webhooks and publishes to Kafka.
- `reconciliation-service/`: consumes payment events, runs idempotency + three-way reconciliation, writes audit logs.
- Why this exists: core payment correctness and audit/compliance flow.

### B. New screenshot-matching Node microservices (`services/*`)
- `services/payment-service/`: HTTP checkout endpoint. Publishes `payment-successful`.
- `services/order-service/`: consumes `payment-successful`. Publishes `order-successful`.
- `services/email-service/`: consumes `order-successful`. Publishes `email-successful`.
- `services/analytic-service/`: consumes all three topics and logs analytics output.
- `services/kafka/admin.js`: creates required demo topics automatically.
- Why created: to mirror the visual architecture in your screenshot and show event choreography.

### C. New storefront UI
- `services/client/`: React app on port `3000`.
- Why created: separate eCommerce frontend where you can click checkout and trigger the Kafka chain.

### D. New Kafka UI
- `kafka-ui` container in `docker-compose.yml` on port `8089`.
- Why created: browse Kafka topics/messages in browser ("Kafka via UI").

### E. Existing operations dashboard enhanced
- `dashboard/` still runs on port `8080`.
- Added links to storefront, payment API, Kafka UI, and reconciliation APIs.
- Why: one operational console for observability and manual event simulation.

## 3. What Was Fixed So It Works
- Installed Java 21 and Maven 3.9.9.
- Fixed compile issue in `AuditIndexer.java` (`Map.of` -> `Map.ofEntries`).
- Fixed test wiring issue in `ReconciliationServiceTest.java` (`@BeforeEach` construction).
- Result: `mvn test` passes.

## 4. Step-by-Step Run Instructions

## Step 1: Start everything
```powershell
./ops/start-demo.ps1
```

## Step 2: Open UIs
- Storefront UI: `http://localhost:3000`
- Operations dashboard: `http://localhost:8080`
- Kafka UI: `http://localhost:8089`
- Kibana: `http://localhost:5601`

## Step 3: Trigger event flow
- In storefront (`:3000`), click `Checkout`.
- Or in dashboard (`:8080`), use checkout simulator form and submit.

## Step 4: Verify results
- Kafka UI (`:8089`): topics `payment-successful`, `order-successful`, `email-successful`, plus reconciliation topics.
- Dashboard (`:8080`): reconciliation summary and audit table update.
- Kibana (`:5601`): indexed reconciliation docs.

## 5. Ports Cheat Sheet
- `3000` storefront client
- `8000` payment-service API
- `8080` operations dashboard
- `8081` webhook-service
- `8082` reconciliation-service
- `8089` Kafka UI
- `5601` Kibana
- `9200` Elasticsearch
- `9092` Kafka broker endpoint

## 6. Where The Full File-By-File Explanation Is
- `docs/file-by-file-explanation-2026-03-13.md`
- `docs/ecommerce-target-architecture.md`
- `docs/runbook-and-ports.md`
