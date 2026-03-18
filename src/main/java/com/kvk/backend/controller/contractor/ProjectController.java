package com.kvk.backend.controller.contractor;

import com.kvk.backend.dto.project.DesignUploadRequestDto;
import com.kvk.backend.dto.project.ProjectResponseDto;
import com.kvk.backend.service.project.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("contractorProjectController")
@RequestMapping("/api/contractor/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getMyProjects(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(projectService.getUserProjects(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getProject(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(projectService.getProjectById(id, userId, false));
    }

    @GetMapping("/bidding")
    public ResponseEntity<List<ProjectResponseDto>> getBiddingProjects() {
        return ResponseEntity.ok(projectService.getAvailableBiddingProjects());
    }

    @PostMapping("/{id}/design")
    public ResponseEntity<ProjectResponseDto> uploadDesign(
            @PathVariable UUID id,
            @RequestBody DesignUploadRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID contractorId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(projectService.uploadDesign(id, dto, contractorId));
    }
}
