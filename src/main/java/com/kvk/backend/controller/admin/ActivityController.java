package com.kvk.backend.controller.admin;

import com.kvk.backend.service.admin.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController("adminActivityController")
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ActivityController {

    private final AnalyticsService analyticsService;

    @GetMapping("/recent-activity")
    public ResponseEntity<List<Map<String, Object>>> getRecentActivity() {
        return ResponseEntity.ok(analyticsService.getRecentActivity());
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<Map<String, Object>>> getAuditLogs() {
        // Audit logs not yet persisted — return empty list
        return ResponseEntity.ok(List.of());
    }
}
