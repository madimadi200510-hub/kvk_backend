package com.kvk.backend.dto.report;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportCustomerCommentDto {
    private String text;
    private LocalDateTime createdAt;
}
