package com.kvk.backend.dto.project;

import com.kvk.backend.model.project.City;
import com.kvk.backend.model.project.DesignStatus;
import com.kvk.backend.model.project.ProjectStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDto {
    private UUID id;
    private String title;
    private City city;
    private String address;
    private String description;
    private ProjectStatus status;
    private Double budgetMin;
    private Double budgetMax;
    private UUID contractorId;
    private UUID supervisorId;
    private DesignStatus designStatus;
    private List<String> designFiles; // resolved URLs, not IDs
    private Boolean designApproved;
    private LocalDateTime createdAt;
    private UUID ownerId;
    
    private Integer roomCount;
    private Double totalArea;
    private String propertyType;
    private String renovationState;
    private List<RoomDto> rooms;
    private Set<String> workTypes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomDto {
        private String id;
        private String name;
        private Double area;
    }
}
