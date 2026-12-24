package com.sentinelgraph.transaction.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.sentinelgraph.transaction.dto.CreateTransactionRequest;
import com.sentinelgraph.transaction.dto.TransactionResponse;
import com.sentinelgraph.transaction.entity.OutboxEventEntity;
import com.sentinelgraph.transaction.entity.TransactionEntity;
import com.sentinelgraph.transaction.repository.OutboxEventRepository;
import com.sentinelgraph.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        if (request.senderId().equals(request.receiverId())){
            throw new IllegalArgumentException("senderId and receiverId must be different");
        }
        String transactionId = "txn-"+ UUID.randomUUID();
        String eventId = "evt-"+ UUID.randomUUID();
        Instant now = Instant.now();

        TransactionEntity txn = TransactionEntity.builder()
                .id(transactionId)
                .senderId(request.senderId())
                .receiver_id(request.receiverId())
                .amount(request.amount())
                .currency(request.currency().toUpperCase())
                .deviceId(request.deviceId())
                .ipAddress(request.ipAddress())
                .timestamp(now)
                .graphStatus(TransactionEntity.GraphStatus.PENDING)
                .build();

        transactionRepository.save(txn);

        String payload = serializeEvent(eventId, txn);

        OutboxEventEntity outboxEvent = OutboxEventEntity.builder()
                .id(eventId)
                .aggregateId(transactionId)
                .eventType("TRANSACTION_CREATED")
                .payload(payload)
                .status(OutboxEventEntity.OutboxStatus.PENDING)
                .createdAt(now)
                .build();

        outboxEventRepository.save(outboxEvent);

        return new TransactionResponse(transactionId,"ACCEPTED",txn.getGraphStatus().name(), now);
    }

    private String serializeEvent(String eventId, TransactionEntity txn) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "eventId", eventId,
                    "eventType","TRANSACTION_CREATED",
                    "version", 1,
                    "transactionId", txn.getId(),
                    "senderId", txn.getSenderId(),
                    "receiverId", txn.getReceiver_id(),
                    "amount", txn.getAmount(),
                    "timestamp", txn.getTimestamp(),
                    "deviceId", txn.getDeviceId() == null? "": txn.getDeviceId(),
                    "ipAddress", txn.getIpAddress() == null? "": txn.getIpAddress()
                    ));
        } catch (JacksonException e) {
            throw new IllegalStateException("failed to serialize outbox payload" + e);
        }
    }
}
