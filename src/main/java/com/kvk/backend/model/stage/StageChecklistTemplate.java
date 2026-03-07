package com.kvk.backend.model.stage;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stage_checklists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageChecklistTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage_type", length = 50, nullable = false)
    private StageType stageType;

    @Column(name = "item_order", nullable = false)
    private Integer itemOrder;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "category")
    private String category;

    @Column(name = "is_required")
    @Builder.Default
    private Boolean isRequired = true;
}
