package com.kvk.backend.repository;

import com.kvk.backend.model.minio.MinioFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MinioFileRepository extends JpaRepository<MinioFile, Long> {
    Optional<MinioFile> findByObjectKey(String objectKey);
}
