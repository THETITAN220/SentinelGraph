package com.sentinelgraph.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateTransactionRequest (
    @NotBlank String senderId,
    @NotBlank String receiverId,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotBlank @Size(min = 3, max = 3) String currency,
    String deviceId,
    String ipAddress
) {}