package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;

public record BalanceResponse(
        BigDecimal balance,
        String currency) {
}
