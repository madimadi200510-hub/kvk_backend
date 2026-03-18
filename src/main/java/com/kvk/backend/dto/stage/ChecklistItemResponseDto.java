package com.kvk.backend.dto.stage;

import com.kvk.backend.model.stage.ChecklistStatus;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistItemResponseDto {
    private Long id;
    private String title;
    private String category;
    private Boolean isRequired;
    private ChecklistStatus status;
}
