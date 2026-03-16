package com.kvk.backend.service.project;

import com.kvk.backend.dto.project.ProjectCreateRequestDto;
import com.kvk.backend.dto.project.ProjectResponseDto;
import com.kvk.backend.dto.project.ProjectUpdateRequestDto;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.model.project.ProjectRoom;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.service.stage.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final StageService stageService;

    @Transactional
    public ProjectResponseDto createProject(ProjectCreateRequestDto dto, UUID clientId) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Project project = Project.builder()
                .client(client)
                .title(dto.getTitle())
                .city(dto.getCity())
                .address(dto.getAddress())
                .description(dto.getDescription())
                .budgetMin(dto.getBudgetMin())
                .budgetMax(dto.getBudgetMax())
                .roomCount(dto.getRoomCount())
                .totalArea(dto.getTotalArea())
                .propertyType(dto.getPropertyType())
                .renovationState(dto.getRenovationState())
                .workTypes(dto.getWorkTypes())
                .build();

        if (dto.getRooms() != null) {
            List<ProjectRoom> rooms = dto.getRooms().stream().map(r -> {
                ProjectRoom room = new ProjectRoom();
                room.setName(r.getName());
                room.setArea(r.getArea());
                room.setProject(project);
                return room;
            }).collect(Collectors.toList());
            project.setRooms(rooms);
        }

        Project savedProject = projectRepository.save(project);

        // Auto-generate the default rough_work and demolition stages using KVK logic
        stageService.generateDefaultStagesForProject(savedProject.getId());

        return mapToDto(savedProject);
    }

    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(UUID id) {
        return projectRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getUserProjects(UUID userId) {
        List<Project> projects = new ArrayList<>();
        projects.addAll(projectRepository.findByClient_IdOrderByCreatedAtDesc(userId));

        if (projects.isEmpty()) {
            projects.addAll(projectRepository.findByContractor_IdOrderByCreatedAtDesc(userId));
        }
        if (projects.isEmpty()) {
            projects.addAll(projectRepository.findBySupervisor_IdOrderByCreatedAtDesc(userId));
        }

        return projects.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProjectResponseDto updateProject(UUID id, ProjectUpdateRequestDto dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
        if (dto.getContractorId() != null) {
            User contractor = userRepository.findById(dto.getContractorId())
                    .orElseThrow(() -> new RuntimeException("Contractor not found"));
            project.setContractor(contractor);
        }
        if (dto.getDesignApproved() != null) {
            project.setDesignApproved(dto.getDesignApproved());
        }
        if (dto.getDesignStatus() != null) {
            project.setDesignStatus(dto.getDesignStatus());
        }

        return mapToDto(projectRepository.save(project));
    }

    private ProjectResponseDto mapToDto(Project project) {
        return ProjectResponseDto.builder()
                .id(project.getId())
                .title(project.getTitle())
                .city(project.getCity())
                .address(project.getAddress())
                .description(project.getDescription())
                .status(project.getStatus())
                .budgetMin(project.getBudgetMin())
                .budgetMax(project.getBudgetMax())
                .contractorId(project.getContractor() != null ? project.getContractor().getId() : null)
                .supervisorId(project.getSupervisor() != null ? project.getSupervisor().getId() : null)
                .designStatus(project.getDesignStatus())
                .designFiles(project.getDesignFiles() != null ? project.getDesignFiles().stream()
                        .map(df -> df.getMinioFile().getId())
                        .collect(Collectors.toList()) : new ArrayList<>())
                .designApproved(project.getDesignApproved())
                .createdAt(project.getCreatedAt())
                .ownerId(project.getClient().getId())
                .roomCount(project.getRoomCount())
                .totalArea(project.getTotalArea())
                .propertyType(project.getPropertyType())
                .renovationState(project.getRenovationState())
                .workTypes(project.getWorkTypes() != null ? new HashSet<>(project.getWorkTypes()) : new HashSet<>())
                .rooms(project.getRooms() != null ? project.getRooms().stream().map(r ->
                    ProjectResponseDto.RoomDto.builder()
                        .id(r.getId())
                        .name(r.getName())
                        .area(r.getArea())
                        .build()
                ).collect(Collectors.toList()) : new ArrayList<>())
                .build();
    }
}
