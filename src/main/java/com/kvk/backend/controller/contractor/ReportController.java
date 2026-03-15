package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.report.ReportCreateRequestDto;
import com.kvk.backend.dto.report.ReportResponseDto;
import com.kvk.backend.service.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("contractorReportController")
@RequestMapping("/api/contractor")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/projects/{projectId}/stages/{stageId}/reports")
    public ResponseEntity<List<ReportResponseDto>> getReportsForStage(
            @PathVariable UUID projectId,
            @PathVariable Long stageId) {
        return ResponseEntity.ok(reportService.getReportsForStage(stageId));
    }

    @PostMapping("/projects/{projectId}/reports")
    public ResponseEntity<ReportResponseDto> submitReport(
            @PathVariable UUID projectId,
            @RequestBody ReportCreateRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(reportService.submitReport(projectId, contractorId, dto));
    }
}
