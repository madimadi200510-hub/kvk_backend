package com.kvk.backend.model.report;

import com.kvk.backend.model.minio.MinioFile;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "report_checklist_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportChecklistImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_item_id", nullable = false)
    private ReportChecklistItem reportItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "minio_file_id", nullable = false)
    private MinioFile minioFile;
}
