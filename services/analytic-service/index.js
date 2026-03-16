import { Kafka } from "kafkajs";

const kafka = new Kafka({
  clientId: "analytic-service",
  brokers: [process.env.KAFKA_BROKER || "kafka:9092"]
});

const consumer = kafka.consumer({ groupId: "analytic-service" });

const run = async () => {
  await consumer.connect();
  await consumer.subscribe({ topics: ["payment-successful", "order-successful", "email-successful"], fromBeginning: false });

  await consumer.run({
    eachMessage: async ({ topic, message }) => {
      const value = JSON.parse(message.value.toString());
      if (topic === "payment-successful") {
        const total = Array.isArray(value.cart)
          ? value.cart.reduce((acc, item) => acc + Number(item.price || 0), 0).toFixed(2)
          : "0.00";
        console.log(`Analytics payment user=${value.userId} total=${total} checkoutId=${value.checkoutId}`);
        return;
      }

      if (topic === "order-successful") {
        console.log(`Analytics order user=${value.userId} orderId=${value.orderId}`);
        return;
      }

      if (topic === "email-successful") {
        console.log(`Analytics email user=${value.userId} emailId=${value.emailId}`);
      }
    }
  });
};

run().catch((err) => {
  console.error("analytic-service error", err);
  process.exit(1);
});
