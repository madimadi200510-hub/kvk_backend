package com.kvk.backend.controller.admin;

import com.kvk.backend.dto.admin.AnalyticsSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("adminAnalyticsController")
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    // TODO: Aggregate JPA logic via AnalyticsService in future sprints. Mocking
    // data for scaffolding.
    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(AnalyticsSummaryDto.builder()
                .targetUsersCount(500L)
                .activeProjectsCount(120L)
                .totalRevenue(5500000.0)
                .openDisputesCount(3L)
                .build());
    }

    @GetMapping("/projects")
    public ResponseEntity<String> getProjectsTrend() {
        return ResponseEntity.ok("Project Trend Data Placeholder");
    }

    @GetMapping("/revenue")
    public ResponseEntity<String> getRevenueTrend() {
        return ResponseEntity.ok("Revenue Trend Data Placeholder");
    }
}
