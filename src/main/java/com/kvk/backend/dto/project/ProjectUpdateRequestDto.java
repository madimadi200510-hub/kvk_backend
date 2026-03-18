package com.kvk.backend.dto.project;

import com.kvk.backend.model.project.DesignStatus;
import com.kvk.backend.model.project.ProjectStatus;
import lombok.Data;
import java.util.UUID;

@Data
public class ProjectUpdateRequestDto {
    private String title;
    private String description;
    private ProjectStatus status;
    private UUID contractorId;
    private UUID supervisorId;
    private Boolean designApproved;
    private DesignStatus designStatus;
    private String comment;
}
