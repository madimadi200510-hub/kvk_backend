package com.kvk.backend.dto.dispute;

import com.kvk.backend.model.dispute.DisputeStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisputeResponseDto {
    private UUID id;
    private UUID projectId;
    private String projectTitle;
    private String reason;
    private DisputeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private String resolutionComment;
    private UUID openedBy;
    private String openedByName;
    private UUID resolvedBy;
}
