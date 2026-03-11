package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayoutCompleteResponse(
        UUID uid,
        String status) {
}
