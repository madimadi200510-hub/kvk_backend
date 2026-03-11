package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record PayoutResponse(
        UUID uid,
        String status) {
}
