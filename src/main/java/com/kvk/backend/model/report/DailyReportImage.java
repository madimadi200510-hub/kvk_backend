package com.kvk.backend.model.report;

import com.kvk.backend.model.minio.MinioFile;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "daily_report_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyReportImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private DailyReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "minio_file_id", nullable = false)
    private MinioFile minioFile;
}
