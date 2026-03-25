package com.kvk.backend.dto.stage;

import com.kvk.backend.model.stage.StageStatus;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageResponseDto {
    private Long id;
    private String title;
    private String description;
    private UUID projectId;
    private StageStatus status;
    private Boolean paymentReleased;
    private Boolean approvedBySupervisor;
    private Boolean approvedByCustomer;
    private Boolean advancePaid;
    private Integer order;
    private Double amount;
}
