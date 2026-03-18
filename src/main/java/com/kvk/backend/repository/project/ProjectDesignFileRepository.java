package com.kvk.backend.repository.project;

import com.kvk.backend.model.project.ProjectDesignFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProjectDesignFileRepository extends JpaRepository<ProjectDesignFile, Long> {
    void deleteAllByProject_Id(UUID projectId);
}
