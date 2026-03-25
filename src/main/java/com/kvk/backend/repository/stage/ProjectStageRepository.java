package com.kvk.backend.repository.stage;

import com.kvk.backend.model.stage.ProjectStage;
import com.kvk.backend.model.stage.StageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectStageRepository extends JpaRepository<ProjectStage, Long> {
    List<ProjectStage> findByProject_IdOrderByStageOrderAsc(UUID projectId);
    List<ProjectStage> findByStatus(StageStatus status);
    List<ProjectStage> findByStatusAndApprovedBySupervisorFalse(StageStatus status);
}
