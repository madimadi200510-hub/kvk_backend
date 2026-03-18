package com.kvk.backend.dto.dispute;

import lombok.Data;

@Data
public class DisputeResolveRequestDto {
    private String resolution; // CUSTOMER, CONTRACTOR, COMPROMISE
    private String comment;
}
