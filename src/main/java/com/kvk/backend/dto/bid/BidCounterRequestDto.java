package com.kvk.backend.dto.bid;

import lombok.Data;

@Data
public class BidCounterRequestDto {
    private Double newAmount;
    private String message;
}
