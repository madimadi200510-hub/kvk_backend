package com.kvk.backend.repository.stage;

import com.kvk.backend.model.stage.ProjectStageChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectStageChecklistRepository extends JpaRepository<ProjectStageChecklist, Long> {
    List<ProjectStageChecklist> findByProjectStage_IdOrderByTemplate_ItemOrderAsc(Long projectStageId);
}
