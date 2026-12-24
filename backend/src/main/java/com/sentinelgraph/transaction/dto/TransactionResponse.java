package com.sentinelgraph.transaction.dto;

import java.time.Instant;

public record TransactionResponse(
        String transactionId,
        String status,
        String graphStatus,
        Instant timestamp
) {}
