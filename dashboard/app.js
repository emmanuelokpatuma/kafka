const RECON_API = "http://localhost:8082/api/reconciliation";
const WEBHOOK_API = "http://localhost:8081/api/webhooks/payments";

async function loadDashboard() {
  const [summaryRes, auditRes] = await Promise.all([
    fetch(`${RECON_API}/summary`),
    fetch(`${RECON_API}/audit`)
  ]);

  const summary = await summaryRes.json();
  const audit = await auditRes.json();

  renderSummary(summary);
  renderAudit(audit);
}

async function submitCheckoutEvent(event) {
  event.preventDefault();
  const form = event.currentTarget;
  const formData = new FormData(form);
  const now = new Date().toISOString();
  const payload = {
    provider: String(formData.get("provider") || "STRIPE"),
    providerEventId: String(formData.get("providerEventId") || ""),
    transactionId: String(formData.get("transactionId") || ""),
    orderId: String(formData.get("orderId") || ""),
    status: String(formData.get("status") || "SUCCEEDED"),
    currency: String(formData.get("currency") || "USD"),
    amount: Number(formData.get("amount") || 0),
    eventTimestamp: now
  };

  const resultBox = document.getElementById("checkoutResult");
  const submitBtn = document.getElementById("submitBtn");
  submitBtn.disabled = true;
  resultBox.textContent = "Sending checkout event...";

  try {
    const res = await fetch(WEBHOOK_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (!res.ok) {
      const errorText = await res.text();
      throw new Error(`HTTP ${res.status} ${res.statusText} - ${errorText}`);
    }

    const data = await res.json();
    resultBox.textContent = `Published to Kafka topic payment-events\n${JSON.stringify(data, null, 2)}`;
    await loadDashboard();
  } catch (err) {
    resultBox.textContent = `Failed to submit checkout event\n${String(err)}`;
  } finally {
    submitBtn.disabled = false;
  }
}

function renderSummary(summary) {
  const target = document.getElementById("summary");
  const keys = ["SETTLED", "PENDING", "FAILED", "ORPHANED"];
  target.innerHTML = keys.map((k) => `
    <div class="pill">
      <div>${k}</div>
      <strong>${summary[k] ?? 0}</strong>
    </div>
  `).join("");
}

function renderAudit(rows) {
  const target = document.getElementById("auditRows");
  target.innerHTML = rows.map((r) => `
    <tr>
      <td>${new Date(r.createdAt).toLocaleString()}</td>
      <td>${r.orderId}</td>
      <td>${r.transactionId}</td>
      <td><span class="badge ${r.decision}">${r.decision}</span></td>
      <td>${r.reason}</td>
    </tr>
  `).join("");
}

document.getElementById("refreshBtn").addEventListener("click", loadDashboard);
document.getElementById("checkoutForm").addEventListener("submit", submitCheckoutEvent);
loadDashboard();
setInterval(loadDashboard, 10000);
