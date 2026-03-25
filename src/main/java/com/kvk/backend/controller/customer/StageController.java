package com.kvk.backend.controller.customer;

import com.kvk.backend.dto.stage.ChecklistItemResponseDto;
import com.kvk.backend.dto.stage.StageResponseDto;
import com.kvk.backend.service.stage.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("customerStageController")
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class StageController {

    private final StageService stageService;

    @GetMapping("/projects/{projectId}/stages")
    public ResponseEntity<List<StageResponseDto>> getStagesForProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(stageService.getStagesForProject(projectId));
    }

    @GetMapping("/stages/{stageId}")
    public ResponseEntity<StageResponseDto> getStageById(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.getStageById(stageId));
    }

    @GetMapping("/stages/{stageId}/checklists")
    public ResponseEntity<List<ChecklistItemResponseDto>> getChecklists(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.getChecklistsForStage(stageId));
    }

    @PostMapping("/stages/{stageId}/prepay")
    public ResponseEntity<StageResponseDto> prepayStage(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.prepayStage(stageId));
    }

    @PostMapping("/stages/{stageId}/approve")
    public ResponseEntity<StageResponseDto> approveStage(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.approveStageByCustomer(stageId));
    }

    @PostMapping("/stages/{stageId}/release")
    public ResponseEntity<StageResponseDto> releasePayment(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.releasePayment(stageId));
    }
}
