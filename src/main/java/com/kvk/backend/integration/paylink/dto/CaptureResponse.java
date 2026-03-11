package com.kvk.backend.integration.paylink.dto;

import java.util.UUID;

public record CaptureResponse(
        UUID uid,
        String status) {
}
