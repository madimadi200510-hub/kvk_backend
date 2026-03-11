package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayLinkInvoiceResponse(
        UUID uid,
        String paymentUrl,
        String status) {
}
