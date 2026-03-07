package com.kvk.backend.dto.report;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportChecklistItemDto {
    private String label;
    private Boolean isDone;
}
