package com.kvk.backend.dto.finance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorEarningEntryDto {
    private Long stageId;
    private String stageTitle;
    private String projectTitle;
    private Double stageAmount;
    private Double commission;
}
