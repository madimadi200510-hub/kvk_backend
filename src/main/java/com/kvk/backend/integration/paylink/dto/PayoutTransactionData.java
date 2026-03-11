package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PayoutTransactionData(
        BigDecimal amount,
        String currency,
        String description,
        UUID requestId) {
}
