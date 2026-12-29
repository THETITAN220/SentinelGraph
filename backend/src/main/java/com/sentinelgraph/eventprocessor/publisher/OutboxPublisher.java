package com.sentinelgraph.eventprocessor.publisher;

import com.sentinelgraph.transaction.entity.OutboxEventEntity;
import com.sentinelgraph.transaction.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${sentinelgraph.kafka.topics.transactions-created}")
    private String transactionsCreatedTopic;

    @Scheduled(fixedDelayString = "${sentinelgraph.outbox.poll-delay-ms:2000}")
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEventEntity> pending =
                outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc(OutboxEventEntity.OutboxStatus.PENDING);

        for (OutboxEventEntity event : pending) {
            try {
                kafkaTemplate
                        .send(transactionsCreatedTopic, event.getAggregateId(), event.getPayload())
                        .get(10, TimeUnit.SECONDS);

                event.setStatus(OutboxEventEntity.OutboxStatus.PUBLISHED);
                outboxEventRepository.save(event);
            } catch (Exception ex) {
                log.error("Failed to publish outbox event id={} aggregateId={}",
                        event.getId(), event.getAggregateId(), ex);
            }
        }
    }
}
