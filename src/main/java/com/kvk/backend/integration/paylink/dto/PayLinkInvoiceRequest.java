package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PayLinkInvoiceRequest(
                BigDecimal amount,
                String currency,
                UUID requestId,
                String trackingId,
                String description,
                String callbackUrl,
                String successUrl,
                String failureUrl,
                String transactionType,
                Boolean doTokenize,
                CustomerDto customer) {
}
