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

    private final com.kvk.backend.service.admin.AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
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
