package com.kvk.backend.integration.paylink.dto;

public record CardAliasInfo(
        String token,
        String mask,
        String cardBrand) {
}
