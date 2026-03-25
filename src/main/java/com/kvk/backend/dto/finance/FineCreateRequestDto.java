package com.kvk.backend.dto.finance;

import lombok.Data;

@Data
public class FineCreateRequestDto {
    private String projectId;
    private String projectName;
    private String contractorId;
    private String reason;
    private Double amount;
}
