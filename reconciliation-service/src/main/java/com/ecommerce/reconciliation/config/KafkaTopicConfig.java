package com.ecommerce.reconciliation.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic paymentEventsTopic(
            @Value("${app.kafka.topic.payment-events}") String name,
            @Value("${app.kafka.topic.partitions:6}") int partitions,
            @Value("${app.kafka.topic.replicas:1}") short replicas) {
        return TopicBuilder.name(name).partitions(partitions).replicas(replicas).build();
    }

    @Bean
    public NewTopic paymentEventsRetryTopic(
            @Value("${app.kafka.topic.payment-events-retry}") String name,
            @Value("${app.kafka.topic.partitions:6}") int partitions,
            @Value("${app.kafka.topic.replicas:1}") short replicas) {
        return TopicBuilder.name(name).partitions(partitions).replicas(replicas).build();
    }

    @Bean
    public NewTopic paymentEventsDlqTopic(
            @Value("${app.kafka.topic.payment-events-dlq}") String name,
            @Value("${app.kafka.topic.partitions:6}") int partitions,
            @Value("${app.kafka.topic.replicas:1}") short replicas) {
        return TopicBuilder.name(name).partitions(partitions).replicas(replicas).build();
    }
}
