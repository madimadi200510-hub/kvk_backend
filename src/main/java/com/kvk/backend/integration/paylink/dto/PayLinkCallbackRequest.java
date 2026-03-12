package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PayLinkCallbackRequest(
        UUID uid,
        String status,
        String trackingId,
        String message,
        String token,
        String bin8,
        String last4,
        UUID invoiceUid,
        BigDecimal amount,
        String currency,
        String description,
        String type,
        String createdAt,
        String paidAt,
        String expiresAt,
        String signature
) {
}
