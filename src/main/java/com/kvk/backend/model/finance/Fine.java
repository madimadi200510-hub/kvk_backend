package com.kvk.backend.model.finance;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine {

    @Id
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", columnDefinition = "VARCHAR(36)", updatable = false, nullable = false)
    private UUID id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "supervisor_id", columnDefinition = "VARCHAR(36)", nullable = false)
    private UUID supervisorId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "project_id", columnDefinition = "VARCHAR(36)")
    private UUID projectId;

    @Column(name = "project_name", nullable = false)
    private String projectName;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "contractor_id", columnDefinition = "VARCHAR(36)")
    private UUID contractorId;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "amount", nullable = false)
    private Double amount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
