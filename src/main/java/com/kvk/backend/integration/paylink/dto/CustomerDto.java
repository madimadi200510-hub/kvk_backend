package com.kvk.backend.integration.paylink.dto;

public record CustomerDto(
        String id,
        String firstName,
        String lastName,
        String phone,
        String email) {
}
