package com.kvk.backend.model.stage;

import com.kvk.backend.model.project.Project;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_stages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    @Builder.Default
    private StageStatus status = StageStatus.PENDING;

    @Column(name = "stage_order", nullable = false)
    private Integer stageOrder;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "payment_released")
    @Builder.Default
    private Boolean paymentReleased = false;

    @Column(name = "approved_by_supervisor")
    @Builder.Default
    private Boolean approvedBySupervisor = false;

    @Column(name = "advance_paid")
    @Builder.Default
    private Boolean advancePaid = false;

    @Column(name = "approved_by_customer")
    @Builder.Default
    private Boolean approvedByCustomer = false;
}
