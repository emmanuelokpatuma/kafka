# File-By-File Explanation (Created/Modified By Copilot)

Date: 2026-03-13

This document explains every file that was created or changed during this session.

## 1. Modified: `reconciliation-service/src/main/java/com/ecommerce/reconciliation/service/AuditIndexer.java`

Why changed:
- Build failed because `Map.of(...)` accepts at most 10 key/value pairs.

What changed:
- Replaced `Map.of(...)` with `Map.ofEntries(...)` and `Map.entry(...)` so 11 fields can be encoded safely.

Outcome:
- Reconciliation service compiles successfully.

## 2. Modified: `reconciliation-service/src/test/java/com/ecommerce/reconciliation/service/ReconciliationServiceTest.java`

Why changed:
- Unit tests failed with null mocks due to test object initialization timing.

What changed:
- Removed inline construction pattern that used uninitialized mock references.
- Added `@BeforeEach` to construct `ReconciliationService` after Mockito initializes mocks.

Outcome:
- `mvn test` now passes for reconciliation tests.

## 3. Modified: `dashboard/index.html`

Why changed:
- You asked where the eCommerce app is and how to access UI + Kafka flow.

What changed:
- Added a "Checkout Simulator (eCommerce UI)" form.
- Added service endpoint link section.
- Kept reconciliation summary and audit table.

Outcome:
- Single dashboard now serves both event submission and reconciliation visibility.

## 4. Modified: `dashboard/app.js`

Why changed:
- Needed to connect checkout simulator to backend and keep Kafka/reconciliation visibility.

What changed:
- Added `WEBHOOK_API` submit flow (`POST :8081/api/webhooks/payments`).
- Kept polling for `summary` and `audit` from reconciliation API (`:8082`).
- Added status output panel for event submission success/failure.

Outcome:
- UI can publish simulated checkout events and observe downstream results.

## 5. Modified: `dashboard/styles.css`

Why changed:
- New checkout form and endpoint links needed styling while preserving existing theme.

What changed:
- Added layout and form styles for links, checkout inputs, and result panel.

Outcome:
- Dashboard remains readable on desktop and mobile with integrated simulator.

## 6. Created: `docs/ecommerce-target-architecture.md`

Why created:
- You requested minimum viable architecture, production hardening, and AWS blueprint with exact services/topics/schemas/ownership.

Contents:
- MVP service list, exact Kafka topics, canonical JSON schemas, ownership boundaries.
- Hardening checklist (idempotency, DLQ, outbox, security, observability).
- AWS deployment blueprint.

## 7. Created: `docs/runbook-and-ports.md`

Why created:
- You requested clarity on where the app is, how everything links, and which ports to use.

Contents:
- Build/start commands, URLs/ports, end-to-end message path, and troubleshooting.

## 8. Created: `docs/file-by-file-explanation-2026-03-13.md`

Why created:
- You requested a document explaining every file/code written from scratch in this session.

Contents:
- This detailed per-file change log.

## 9. Created: `services/payment-service/*`

Why created:
- You requested the same microservice shape as the screenshot (`payment-service`).

What was added:
- `services/payment-service/package.json`: Node dependencies and start script.
- `services/payment-service/index.js`: Express API `/payment-service` that publishes `payment-successful` events to Kafka.
- `services/payment-service/Dockerfile`: containerized runtime.

## 10. Created: `services/order-service/*`

Why created:
- Required from screenshot and to continue event chain.

What was added:
- Kafka consumer of `payment-successful` and producer of `order-successful`.

## 11. Created: `services/email-service/*`

Why created:
- Required from screenshot and to continue event chain.

What was added:
- Kafka consumer of `order-successful` and producer of `email-successful`.

## 12. Created: `services/analytic-service/*`

Why created:
- Required from screenshot to observe event analytics.

What was added:
- Kafka consumer of `payment-successful`, `order-successful`, and `email-successful`.

## 13. Created: `services/kafka/*`

Why created:
- Required from screenshot (`kafka/admin`) to ensure demo topics exist.

What was added:
- `admin.js` that creates required topics at startup.

## 14. Created: `services/client/*`

Why created:
- You asked for a separate React storefront app.

What was added:
- Vite React app with checkout button posting to `payment-service`.
- Styled storefront page and Dockerfile exposing `:3000`.

## 15. Modified: `docker-compose.yml`

Why changed:
- To run all screenshot services with your existing platform.

What changed:
- Added `kafka-admin`, `payment-service`, `order-service`, `email-service`, `analytic-service`, `client`.
- Switched Kafka image to Redpanda for reliable local startup and Kafka compatibility.
- Fixed build contexts for each service folder.

## 16. Modified: `docs/runbook-and-ports.md`

Why changed:
- Added ports and runtime path for new services.

## 17. Modified: `dashboard/index.html`

Why changed:
- Added quick links to `Storefront Client :3000` and `Payment Service :8000`.

## 18. Modified: `docker-compose.yml` and `docs/runbook-and-ports.md` (Kafka UI)

Why changed:
- You requested Kafka access via UI.

What changed:
- Added `kafka-ui` container (`provectuslabs/kafka-ui`) on `:8089`.
- Added dashboard and runbook references for Kafka UI access.

## Verification summary
- Java installed: Temurin 21.
- Maven installed: 3.9.9.
- Build status: `mvn test` passed.
- Runtime note: Docker engine was not running at the time of validation, so container runtime checks require starting Docker Desktop first.
