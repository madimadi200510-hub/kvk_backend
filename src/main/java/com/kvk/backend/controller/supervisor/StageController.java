package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.stage.ChecklistItemResponseDto;
import com.kvk.backend.dto.stage.StageRejectRequestDto;
import com.kvk.backend.dto.stage.StageResponseDto;
import com.kvk.backend.service.stage.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController("supervisorStageController")
@RequestMapping("/api/supervisor")
@RequiredArgsConstructor
public class StageController {

    private final StageService stageService;

    @GetMapping("/projects/{projectId}/stages")
    public ResponseEntity<List<StageResponseDto>> getStagesForProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(stageService.getStagesForProject(projectId));
    }

    @GetMapping("/stages/pending-review")
    public ResponseEntity<List<StageResponseDto>> getAllPendingReviewStages() {
        return ResponseEntity.ok(stageService.getAllPendingReviewStages());
    }

    @GetMapping("/stages/{stageId}")
    public ResponseEntity<StageResponseDto> getStageById(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.getStageById(stageId));
    }

    @GetMapping("/stages/{stageId}/checklists")
    public ResponseEntity<List<ChecklistItemResponseDto>> getChecklists(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.getChecklistsForStage(stageId));
    }

    @PostMapping("/stages/{stageId}/approve")
    public ResponseEntity<StageResponseDto> approveStage(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.approveStageBySupervisor(stageId));
    }

    @PostMapping("/stages/{stageId}/reject")
    public ResponseEntity<StageResponseDto> rejectStage(
            @PathVariable Long stageId,
            @RequestBody StageRejectRequestDto dto) {
        return ResponseEntity.ok(stageService.rejectStage(stageId, dto));
    }
}
