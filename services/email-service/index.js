import { Kafka } from "kafkajs";

const kafka = new Kafka({
  clientId: "email-service",
  brokers: [process.env.KAFKA_BROKER || "kafka:9092"]
});

const producer = kafka.producer();
const consumer = kafka.consumer({ groupId: "email-service" });

const run = async () => {
  await producer.connect();
  await consumer.connect();
  await consumer.subscribe({ topic: "order-successful", fromBeginning: false });

  await consumer.run({
    eachMessage: async ({ message }) => {
      const value = JSON.parse(message.value.toString());
      const emailId = `mail_${Date.now()}`;

      console.log(`Email sent user=${value.userId} orderId=${value.orderId} emailId=${emailId}`);

      await producer.send({
        topic: "email-successful",
        messages: [
          {
            key: value.orderId,
            value: JSON.stringify({
              userId: value.userId,
              orderId: value.orderId,
              emailId,
              sentAt: new Date().toISOString()
            })
          }
        ]
      });
    }
  });
};

run().catch((err) => {
  console.error("email-service error", err);
  process.exit(1);
});
