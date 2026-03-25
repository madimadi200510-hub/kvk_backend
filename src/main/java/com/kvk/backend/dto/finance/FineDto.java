package com.kvk.backend.dto.finance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineDto {
    private UUID id;
    private UUID projectId;
    private String projectName;
    private UUID contractorId;
    private String reason;
    private Double amount;
    private LocalDateTime createdAt;
}
