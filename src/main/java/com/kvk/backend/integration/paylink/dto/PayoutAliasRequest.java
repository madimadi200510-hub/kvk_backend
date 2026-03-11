package com.kvk.backend.integration.paylink.dto;

public record PayoutAliasRequest(
        String token,
        PayoutTransactionData transaction) {
}
