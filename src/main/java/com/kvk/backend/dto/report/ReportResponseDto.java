package com.kvk.backend.dto.report;

import com.kvk.backend.model.report.ReportStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponseDto {
    private UUID id;
    private UUID projectId;
    private Long stageId;
    private String stageTitle;
    private String summary;
    private List<Long> imageIds;
    private List<ReportChecklistItemDto> checklist;
    private ReportStatus status;
    private List<ReportCustomerCommentDto> customerComments;
    private LocalDateTime createdAt;
}
