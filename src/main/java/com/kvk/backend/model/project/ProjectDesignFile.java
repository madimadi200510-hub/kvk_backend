package com.kvk.backend.model.project;

import com.kvk.backend.model.minio.MinioFile;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "project_design_files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDesignFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "minio_file_id", nullable = false)
    private MinioFile minioFile;
}
