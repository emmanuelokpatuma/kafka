# Runtime Runbook And Ports

Date: 2026-03-13

## 1. Prerequisites
- Docker Desktop running (Linux engine must be active).
- Java 21 installed.
- Maven 3.9.9 installed.

## 2. Build and test
```powershell
mvn test
```

## 3. Start full stack
```powershell
docker compose up -d
```

Beginner one-command path:
```powershell
./ops/start-demo.ps1
```

## 4. Access URLs
- React storefront client: `http://localhost:3000`
- Payment API (Node): `http://localhost:8000/payment-service`
- eCommerce + reconciliation dashboard UI: `http://localhost:8080`
- Webhook producer API: `http://localhost:8081/api/webhooks/payments`
- Reconciliation query API: `http://localhost:8082/api/reconciliation/summary`
- Reconciliation audit API: `http://localhost:8082/api/reconciliation/audit`
- Kafka UI (topics/messages browser): `http://localhost:8089`
- Elasticsearch: `http://localhost:9200`
- Kibana: `http://localhost:5601`
- Kafka broker (client/bootstrap): `localhost:9092`
- Redis: `localhost:6379`
- Postgres: `localhost:5432`

## 5. End-to-end flow
1. Open `http://localhost:8080`.
2. Optional: open `http://localhost:3000` and click checkout in the React client.
3. Use dashboard "Checkout Simulator" or storefront checkout to submit an event.
3. Event goes to `webhook-service` on `:8081`.
4. `webhook-service` publishes to Kafka topic `payment-events`.
5. `reconciliation-service` consumes and performs idempotent three-way reconciliation.
6. Decision is stored in Postgres audit table and indexed to Elasticsearch.
7. Dashboard auto-refreshes summary and audit table from `:8082`.

Node event chain from screenshot-compatible services:
1. React client (`:3000`) calls `payment-service` (`:8000`).
2. `payment-service` publishes `payment-successful`.
3. `order-service` consumes and publishes `order-successful`.
4. `email-service` consumes and publishes `email-successful`.
5. `analytic-service` consumes all three topics and logs analytics output.

## 6. Troubleshooting
- If `docker compose up -d` fails with named pipe errors, start Docker Desktop first.
- If dashboard shows request failures, check service containers:
```powershell
docker compose ps
```
- Tail reconciliation logs:
```powershell
docker compose logs -f reconciliation-service
```

## 7. Beginner Docs
- `docs/novice-step-by-step-guide.md`
- `docs/file-by-file-explanation-2026-03-13.md`
