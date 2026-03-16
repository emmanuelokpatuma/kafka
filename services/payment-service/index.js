import express from "express";
import cors from "cors";
import { Kafka } from "kafkajs";

const app = express();

app.use(cors({ origin: "*" }));
app.use(express.json());

const kafka = new Kafka({
  clientId: "payment-service",
  brokers: [process.env.KAFKA_BROKER || "kafka:9092"]
});

const producer = kafka.producer();

const connectToKafka = async () => {
  try {
    await producer.connect();
    console.log("payment-service producer connected");
  } catch (err) {
    console.error("payment-service kafka connect error", err);
    process.exit(1);
  }
};

app.get("/health", (_req, res) => {
  res.status(200).json({ status: "ok", service: "payment-service" });
});

app.post("/payment-service", async (req, res) => {
  const { cart = [], userId = "demo-user" } = req.body;
  const checkoutId = `chk_${Date.now()}`;

  try {
    await producer.send({
      topic: "payment-successful",
      messages: [
        {
          key: checkoutId,
          value: JSON.stringify({ userId, cart, checkoutId, createdAt: new Date().toISOString() })
        }
      ]
    });

    return res.status(200).json({
      message: "Payment successful",
      checkoutId,
      eventTopic: "payment-successful"
    });
  } catch (err) {
    console.error("payment publish failed", err);
    return res.status(500).json({ error: "Failed to publish payment event" });
  }
});

const port = Number(process.env.PORT || 8000);
app.listen(port, async () => {
  await connectToKafka();
  console.log(`payment-service running on port ${port}`);
});
