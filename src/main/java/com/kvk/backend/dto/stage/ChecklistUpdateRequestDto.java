package com.kvk.backend.dto.stage;

import lombok.Data;

@Data
public class ChecklistUpdateRequestDto {
    private String status; // COMPLETED, NA, PENDING
}
