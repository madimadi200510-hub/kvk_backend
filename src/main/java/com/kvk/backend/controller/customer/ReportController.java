package com.kvk.backend.controller.customer;

import com.kvk.backend.dto.report.ReportCommentRequestDto;
import com.kvk.backend.dto.report.ReportResponseDto;
import com.kvk.backend.service.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("customerReportController")
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/projects/{projectId}/stages/{stageId}/reports")
    public ResponseEntity<List<ReportResponseDto>> getReportsForStage(
            @PathVariable UUID projectId,
            @PathVariable Long stageId) {
        return ResponseEntity.ok(reportService.getReportsForStage(stageId));
    }

    @PostMapping("/reports/{reportId}/approve")
    public ResponseEntity<ReportResponseDto> approveReport(@PathVariable UUID reportId) {
        return ResponseEntity.ok(reportService.approveReport(reportId));
    }

    @PostMapping("/reports/{reportId}/request-fix")
    public ResponseEntity<ReportResponseDto> requestFix(
            @PathVariable UUID reportId,
            @RequestBody ReportCommentRequestDto dto) {
        return ResponseEntity.ok(reportService.requestFix(reportId, dto));
    }

    @PostMapping("/reports/{reportId}/comments")
    public ResponseEntity<ReportResponseDto> addComment(
            @PathVariable UUID reportId,
            @RequestBody ReportCommentRequestDto dto) {
        return ResponseEntity.ok(reportService.addComment(reportId, dto));
    }
}
