package com.kvk.backend.repository.report;

import com.kvk.backend.model.report.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, UUID> {
    List<DailyReport> findByProject_IdOrderByCreatedAtDesc(UUID projectId);

    List<DailyReport> findByStage_IdOrderByCreatedAtDesc(Long stageId);
}
