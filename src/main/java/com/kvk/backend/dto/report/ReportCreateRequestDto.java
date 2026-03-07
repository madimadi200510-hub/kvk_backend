package com.kvk.backend.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class ReportCreateRequestDto {
    private Long stageId;
    private String summary;
    private List<Long> imageIds;
    private List<ReportChecklistItemRequestDto> checklist;
}
