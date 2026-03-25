package com.kvk.backend.controller.supervisor;

import com.kvk.backend.dto.project.ProjectResponseDto;
import com.kvk.backend.service.project.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("supervisorProjectController")
@RequestMapping("/api/supervisor/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getMyProjects(
            @AuthenticationPrincipal UserDetails userDetails) {
        // Supervisors have platform-wide oversight — return all projects
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getProject(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        // Supervisors have platform-wide read access to any project
        return ResponseEntity.ok(projectService.getProjectById(id, userId, true));
    }
}
