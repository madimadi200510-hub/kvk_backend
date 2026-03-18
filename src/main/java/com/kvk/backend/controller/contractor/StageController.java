package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.stage.ChecklistItemResponseDto;
import com.kvk.backend.dto.stage.ChecklistUpdateRequestDto;
import com.kvk.backend.dto.stage.StageResponseDto;
import com.kvk.backend.service.stage.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("contractorStageController")
@RequestMapping("/api/contractor")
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

    @PatchMapping("/checklists/{checklistId}")
    public ResponseEntity<ChecklistItemResponseDto> updateChecklistItem(
            @PathVariable Long checklistId,
            @RequestBody ChecklistUpdateRequestDto dto) {
        return ResponseEntity.ok(stageService.updateChecklistItem(checklistId, dto));
    }

    @PostMapping("/stages/{stageId}/start")
    public ResponseEntity<StageResponseDto> startStage(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.startStage(stageId));
    }

    @PostMapping("/stages/{stageId}/review")
    public ResponseEntity<StageResponseDto> submitForReview(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.submitForReview(stageId));
    }
}
