package com.kvk.backend.dto.project;

import com.kvk.backend.model.project.City;
import lombok.Data;

@Data
public class ProjectCreateRequestDto {
    private String title;
    private City city;
    private String address;
    private String description;
    private Double budgetMin;
    private Double budgetMax;
}
