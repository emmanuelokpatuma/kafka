import { useMemo, useState } from "react";

const API_BASE = import.meta.env.VITE_PAYMENT_API || "http://localhost:8000";

const PRODUCTS = [
  { id: 1, name: "Arc Runner Sneaker", price: 129.9 },
  { id: 2, name: "Orbit Sport Cap", price: 29.5 },
  { id: 3, name: "Flux Tee", price: 49.0 }
];

export default function App() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);

  const total = useMemo(
    () => PRODUCTS.reduce((sum, item) => sum + item.price, 0).toFixed(2),
    []
  );

  const checkout = async () => {
    setLoading(true);
    setResult(null);

    try {
      const response = await fetch(`${API_BASE}/payment-service`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          userId: "ui-demo-user",
          cart: PRODUCTS
        })
      });

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const data = await response.json();
      setResult({ ok: true, data });
    } catch (err) {
      setResult({ ok: false, message: String(err) });
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="page">
      <section className="card">
        <h1>Storefront Client</h1>
        <p>Checkout publishes Kafka event chain: payment -> order -> email -> analytics.</p>

        <div className="products">
          {PRODUCTS.map((item) => (
            <div key={item.id} className="product">
              <span>{item.name}</span>
              <strong>${item.price.toFixed(2)}</strong>
            </div>
          ))}
        </div>

        <div className="checkout">
          <div>
            <small>Total</small>
            <h2>${total}</h2>
          </div>
          <button disabled={loading} onClick={checkout}>
            {loading ? "Processing..." : "Checkout"}
          </button>
        </div>

        {result && result.ok && (
          <pre className="result success">{JSON.stringify(result.data, null, 2)}</pre>
        )}
        {result && !result.ok && (
          <pre className="result error">{result.message}</pre>
        )}
      </section>
    </main>
  );
}
