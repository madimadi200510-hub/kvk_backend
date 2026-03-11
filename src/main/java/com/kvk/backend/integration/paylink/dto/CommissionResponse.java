package com.kvk.backend.integration.paylink.dto;

import java.math.BigDecimal;

public record CommissionResponse(
        BigDecimal amount,
        BigDecimal commissionAmount,
        String brand,
        String issuerCountry) {
}
