package com.kvk.backend.dto.bid;

import lombok.Data;

@Data
public class BidCreateRequestDto {
    private Double amount;
    private String message;
}
