package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayLinkInvoiceInfo(
        UUID uid,
        String paymentUrl,
        String status) {
}
