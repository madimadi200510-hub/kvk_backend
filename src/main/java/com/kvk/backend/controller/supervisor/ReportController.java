package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.report.ReportResponseDto;
import com.kvk.backend.service.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("supervisorReportController")
@RequestMapping("/api/supervisor")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/projects/{projectId}/stages/{stageId}/reports")
    public ResponseEntity<List<ReportResponseDto>> getReportsForStage(
            @PathVariable UUID projectId,
            @PathVariable Long stageId) {
        return ResponseEntity.ok(reportService.getReportsForStage(stageId));
    }
}
