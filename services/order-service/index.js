import { Kafka } from "kafkajs";

const kafka = new Kafka({
  clientId: "order-service",
  brokers: [process.env.KAFKA_BROKER || "kafka:9092"]
});

const producer = kafka.producer();
const consumer = kafka.consumer({ groupId: "order-service" });

const run = async () => {
  await producer.connect();
  await consumer.connect();
  await consumer.subscribe({ topic: "payment-successful", fromBeginning: false });

  await consumer.run({
    eachMessage: async ({ message }) => {
      const value = JSON.parse(message.value.toString());
      const orderId = `ord_${Date.now()}`;

      console.log(`Order created for user=${value.userId} orderId=${orderId}`);

      await producer.send({
        topic: "order-successful",
        messages: [
          {
            key: orderId,
            value: JSON.stringify({
              userId: value.userId,
              orderId,
              checkoutId: value.checkoutId,
              createdAt: new Date().toISOString()
            })
          }
        ]
      });
    }
  });
};

run().catch((err) => {
  console.error("order-service error", err);
  process.exit(1);
});
