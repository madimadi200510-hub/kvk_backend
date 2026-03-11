package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record IdempotencyRequest(
        UUID requestId) {
}
