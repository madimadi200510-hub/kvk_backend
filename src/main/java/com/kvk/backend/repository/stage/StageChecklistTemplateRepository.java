package com.kvk.backend.repository.stage;

import com.kvk.backend.model.stage.StageChecklistTemplate;
import com.kvk.backend.model.stage.StageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StageChecklistTemplateRepository extends JpaRepository<StageChecklistTemplate, Long> {
    List<StageChecklistTemplate> findByStageTypeOrderByItemOrderAsc(StageType stageType);
}
