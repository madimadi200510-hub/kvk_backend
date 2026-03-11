package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PayLinkRefundRequest(
        UUID requestId,
        BigDecimal amount, // null for full refund
        String reason) {
}
