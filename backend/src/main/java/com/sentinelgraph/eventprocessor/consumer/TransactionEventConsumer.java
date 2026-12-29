package com.sentinelgraph.eventprocessor.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;

    public TransactionEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${sentinelgraph.kafka.topics.transactions-created}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onMessage(String payload, Acknowledgment ack) throws Exception {
        JsonNode node = objectMapper.readTree(payload);
        String eventId = node.path("eventId").asString();
        String transactionId = node.path("transactionId").asString();

        if (eventId.isBlank() || transactionId.isBlank()) {
            throw new IllegalArgumentException("Malformed transaction event payload");
        }

        log.info("Consumed transaction eventId={} txnId={}", eventId, transactionId);
        ack.acknowledge();
    }
}