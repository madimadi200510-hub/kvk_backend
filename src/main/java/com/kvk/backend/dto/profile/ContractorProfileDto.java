package com.kvk.backend.dto.profile;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractorProfileDto {
    private UUID id;
    private String name;
    private Double rating;
    private String experience;
    private List<String> specializations;
    private String description;
    private String avatarUrl;
}
