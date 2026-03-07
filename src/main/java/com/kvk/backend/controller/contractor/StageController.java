package com.kvk.backend.controller.contractor;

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

    @PostMapping("/stages/{stageId}/review")
    public ResponseEntity<StageResponseDto> submitForReview(@PathVariable Long stageId) {
        return ResponseEntity.ok(stageService.submitForReview(stageId));
    }
}
