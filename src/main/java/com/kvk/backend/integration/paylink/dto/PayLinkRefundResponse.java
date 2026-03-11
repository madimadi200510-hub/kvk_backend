package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayLinkRefundResponse(
        UUID uid,
        String status) {
}
