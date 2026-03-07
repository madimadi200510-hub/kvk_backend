package com.kvk.backend.common.repository;

import com.kvk.backend.common.entity.MinioFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MinioFileRepository extends JpaRepository<MinioFile, Long> {
    Optional<MinioFile> findByObjectKey(String objectKey);
}
