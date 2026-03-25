package com.kvk.backend.service.project;

import com.kvk.backend.dto.project.DesignUploadRequestDto;
import com.kvk.backend.dto.project.ProjectCreateRequestDto;
import com.kvk.backend.dto.project.ProjectResponseDto;
import com.kvk.backend.dto.project.ProjectUpdateRequestDto;
import com.kvk.backend.model.minio.MinioFile;
import com.kvk.backend.model.project.DesignStatus;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.model.project.ProjectDesignFile;
import com.kvk.backend.model.project.ProjectRoom;
import com.kvk.backend.model.project.ProjectStatus;
import com.kvk.backend.repository.project.ProjectDesignFileRepository;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.service.MinioService;
import com.kvk.backend.service.stage.StageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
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
    private final MinioService minioService;
    private final ProjectDesignFileRepository designFileRepository;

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

        // Link any customer-uploaded reference photos
        if (dto.getAttachmentFileIds() != null && !dto.getAttachmentFileIds().isEmpty()) {
            for (Long fileId : dto.getAttachmentFileIds()) {
                MinioFile minioFile = minioService.findById(fileId);
                ProjectDesignFile pf = new ProjectDesignFile();
                pf.setProject(savedProject);
                pf.setMinioFile(minioFile);
                designFileRepository.save(pf);
            }
        }

        // Auto-generate the default rough_work and demolition stages using KVK logic
        stageService.generateDefaultStagesForProject(savedProject.getId());

        return mapToDto(savedProject);
    }

    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(UUID id, UUID userId, boolean isAdmin) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!isAdmin && project.getStatus() != com.kvk.backend.model.project.ProjectStatus.BIDDING
                && !isParticipant(project, userId)) {
            throw new RuntimeException("Forbidden: You do not have access to this project");
        }

        return mapToDto(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getUserProjects(UUID userId) {
        return projectRepository.findByParticipantId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getProjectsByStatus(com.kvk.backend.model.project.ProjectStatus status) {
        return projectRepository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAvailableBiddingProjects() {
        return projectRepository
                .findByStatusAndContractorIsNullOrderByCreatedAtDesc(
                        com.kvk.backend.model.project.ProjectStatus.BIDDING)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProjectResponseDto updateProject(UUID id, ProjectUpdateRequestDto dto, UUID userId, boolean isAdmin) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!isAdmin && !isParticipant(project, userId)) {
            throw new RuntimeException("Forbidden: You do not have access to this project");
        }

        if (dto.getTitle() != null) {
            project.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            project.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
        if (dto.getContractorId() != null) {
            User contractor = userRepository.findById(dto.getContractorId())
                    .orElseThrow(() -> new RuntimeException("Contractor not found"));
            project.setContractor(contractor);
        }
        if (dto.getSupervisorId() != null) {
            User supervisor = userRepository.findById(dto.getSupervisorId())
                    .orElseThrow(() -> new RuntimeException("Supervisor not found"));
            project.setSupervisor(supervisor);
        }
        if (dto.getDesignApproved() != null) {
            project.setDesignApproved(dto.getDesignApproved());
        }
        if (dto.getDesignStatus() != null) {
            project.setDesignStatus(dto.getDesignStatus());
            // Auto-transition project status based on design status
            if (dto.getDesignStatus() == DesignStatus.UPLOADED && project.getStatus() == ProjectStatus.AGREED) {
                project.setStatus(ProjectStatus.CONTRACTOR_SELECTED);
            } else if (dto.getDesignStatus() == DesignStatus.APPROVED) {
                project.setStatus(ProjectStatus.ACTIVE);
            }
        }

        return mapToDto(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponseDto uploadDesign(UUID projectId, DesignUploadRequestDto dto, UUID contractorId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getContractor() == null || !project.getContractor().getId().equals(contractorId)) {
            throw new AccessDeniedException("Access denied: you are not the contractor of this project");
        }

        // Clear existing design files and link new ones
        designFileRepository.deleteAllByProject_Id(projectId);

        if (dto.getFileIds() != null) {
            for (Long fileId : dto.getFileIds()) {
                MinioFile minioFile = minioService.findById(fileId);
                ProjectDesignFile designFile = ProjectDesignFile.builder()
                        .project(project)
                        .minioFile(minioFile)
                        .build();
                designFileRepository.save(designFile);
            }
        }

        project.setDesignStatus(DesignStatus.UPLOADED);
        project.setDesignApproved(false);
        project.setStatus(ProjectStatus.CONTRACTOR_SELECTED);

        return mapToDto(projectRepository.save(project));
    }

    private boolean isParticipant(Project project, UUID userId) {
        return project.getClient().getId().equals(userId) ||
                (project.getContractor() != null && project.getContractor().getId().equals(userId)) ||
                (project.getSupervisor() != null && project.getSupervisor().getId().equals(userId));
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
                        .map(df -> {
                            try {
                                return minioService.getFileUrl(df.getMinioFile());
                            } catch (Exception e) {
                                return null;
                            }
                        })
                        .filter(url -> url != null)
                        .collect(Collectors.toList()) : new ArrayList<>())
                .designApproved(project.getDesignApproved())
                .createdAt(project.getCreatedAt())
                .ownerId(project.getClient().getId())
                .roomCount(project.getRoomCount())
                .totalArea(project.getTotalArea())
                .propertyType(project.getPropertyType())
                .renovationState(project.getRenovationState())
                .workTypes(project.getWorkTypes() != null ? new HashSet<>(project.getWorkTypes()) : new HashSet<>())
                .rooms(project.getRooms() != null ? project.getRooms().stream()
                        .map(r -> ProjectResponseDto.RoomDto.builder()
                                .id(r.getId())
                                .name(r.getName())
                                .area(r.getArea())
                                .build())
                        .collect(Collectors.toList()) : new ArrayList<>())
                .build();
    }
}
