package com.kvk.backend.dto.project;

import lombok.Data;

@Data
public class ProjectCreateRequestDto {
    private String title;
    private String address;
    private String description;
    private Double budgetMin;
    private Double budgetMax;
}
