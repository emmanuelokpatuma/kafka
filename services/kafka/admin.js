import { Kafka } from "kafkajs";

const kafka = new Kafka({
  clientId: "kafka-admin",
  brokers: [process.env.KAFKA_BROKER || "kafka:9092"]
});

const admin = kafka.admin();

const run = async () => {
  await admin.connect();
  await admin.createTopics({
    waitForLeaders: true,
    topics: [
      { topic: "payment-successful", numPartitions: 3, replicationFactor: 1 },
      { topic: "order-successful", numPartitions: 3, replicationFactor: 1 },
      { topic: "email-successful", numPartitions: 3, replicationFactor: 1 }
    ]
  });

  console.log("Kafka demo topics ensured");
  await admin.disconnect();
};

run().catch(async (err) => {
  console.error("kafka-admin error", err);
  try {
    await admin.disconnect();
  } catch (_e) {
    // no-op
  }
  process.exit(1);
});
