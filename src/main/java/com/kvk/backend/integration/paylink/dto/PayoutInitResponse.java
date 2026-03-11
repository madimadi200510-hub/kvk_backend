package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayoutInitResponse(
        UUID uid,
        String status) {
}
