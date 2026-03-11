package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CaptureRequest(
        UUID requestId,
        BigDecimal amount) {
}
