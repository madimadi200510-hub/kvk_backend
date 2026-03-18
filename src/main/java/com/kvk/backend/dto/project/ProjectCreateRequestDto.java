package com.kvk.backend.dto.project;

import com.kvk.backend.model.project.City;
import lombok.Data;
import java.util.List;
import java.util.Set;

@Data
public class ProjectCreateRequestDto {
    private String title;
    private City city;
    private String address;
    private String description;
    private Double budgetMin;
    private Double budgetMax;
    private Integer roomCount;
    private Double totalArea;
    private String propertyType;
    private String renovationState;
    private List<RoomDto> rooms;
    private Set<String> workTypes;
    // Optional reference photos uploaded by customer during project creation
    private List<Long> attachmentFileIds;

    @Data
    public static class RoomDto {
        private String name;
        private Double area;
    }
}
