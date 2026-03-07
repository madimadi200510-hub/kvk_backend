package com.kvk.backend.model.report;

import com.kvk.backend.model.stage.ProjectStageChecklist;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "report_checklist_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportChecklistItem {

    @Id
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", columnDefinition = "VARCHAR(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private DailyReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_item_id", nullable = false)
    private ProjectStageChecklist checklistItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    @Builder.Default
    private ReportItemStatus status = ReportItemStatus.NOT_STARTED;

    @Column(name = "comment", length = 200)
    private String comment;

    // We can leave this as a basic JSONB relationship for now,
    // or we might create a ReportChecklistImage linking table if the user requests
    // it.
    // Given the previous requirement let's make it a relational table right away.
    @OneToMany(mappedBy = "reportItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReportChecklistImage> photos;
}
