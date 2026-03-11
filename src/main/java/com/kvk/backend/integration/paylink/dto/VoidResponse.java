package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record VoidResponse(
        UUID uid,
        String status) {
}
