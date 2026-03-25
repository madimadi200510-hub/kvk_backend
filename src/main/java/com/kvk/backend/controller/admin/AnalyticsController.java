package com.kvk.backend.controller.admin;

import com.kvk.backend.dto.admin.AnalyticsSummaryDto;
import com.kvk.backend.service.admin.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController("adminAnalyticsController")
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/kpis")
    public ResponseEntity<List<Map<String, Object>>> getKpis() {
        return ResponseEntity.ok(analyticsService.getKpis());
    }

    @GetMapping("/projects")
    public ResponseEntity<Map<String, Integer>> getProjectsByCity() {
        return ResponseEntity.ok(analyticsService.getProjectsByCity());
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<Map<String, Object>>> getRevenueTrend() {
        return ResponseEntity.ok(analyticsService.getRevenueChart());
    }
}
