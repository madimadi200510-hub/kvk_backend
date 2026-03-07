package com.kvk.backend.dto.report;

import lombok.Data;

@Data
public class ReportChecklistItemRequestDto {
    private Long projectStageChecklistId;
    private String status;
    private String comment;
    private java.util.List<Long> photoIds;
}
