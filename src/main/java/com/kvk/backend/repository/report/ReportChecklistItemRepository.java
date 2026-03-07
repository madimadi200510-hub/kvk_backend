package com.kvk.backend.repository.report;

import com.kvk.backend.model.report.ReportChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReportChecklistItemRepository extends JpaRepository<ReportChecklistItem, UUID> {
    List<ReportChecklistItem> findByReport_Id(UUID reportId);
}
