package com.ecommerce.reconciliation.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import com.ecommerce.reconciliation.domain.ReconciliationDecision;
import com.ecommerce.reconciliation.event.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class AuditIndexer {

    private static final Logger log = LoggerFactory.getLogger(AuditIndexer.class);

    private final ElasticsearchClient elasticsearchClient;

    @Value("${app.elasticsearch.index-name:payment-reconciliation-audit}")
    private String indexName;

    public AuditIndexer(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    public void index(PaymentEvent event, ReconciliationDecision decision, String reason) {
        Map<String, Object> document = Map.ofEntries(
            Map.entry("provider", event.provider()),
            Map.entry("providerEventId", event.providerEventId()),
            Map.entry("transactionId", event.transactionId()),
            Map.entry("orderId", event.orderId()),
            Map.entry("status", event.status()),
            Map.entry("currency", event.currency()),
            Map.entry("amount", event.amount()),
            Map.entry("decision", decision.name()),
            Map.entry("reason", reason),
            Map.entry("eventTimestamp", event.eventTimestamp().toString()),
            Map.entry("indexedAt", Instant.now().toString())
        );

        try {
            elasticsearchClient.index(i -> i.index(indexName).document(document));
        } catch (ElasticsearchException | IOException ex) {
            log.warn("Failed to index providerEventId={} in Elasticsearch", event.providerEventId(), ex);
        }
    }
}
