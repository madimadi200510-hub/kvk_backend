package com.kvk.backend.service.dispute;

import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.dto.dispute.DisputeCreateRequestDto;
import com.kvk.backend.dto.dispute.DisputeResolveRequestDto;
import com.kvk.backend.dto.dispute.DisputeResponseDto;
import com.kvk.backend.model.dispute.Dispute;
import com.kvk.backend.model.dispute.DisputeStatus;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.repository.dispute.DisputeRepository;
import com.kvk.backend.repository.project.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeRepository disputeRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public DisputeResponseDto createDispute(UUID projectId, DisputeCreateRequestDto dto, UUID initiatorId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        User initiator = userRepository.findById(initiatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Dispute dispute = Dispute.builder()
                .project(project)
                .initiator(initiator)
                .reason(dto.getReason())
                .status(DisputeStatus.OPEN)
                .build();

        return mapToDto(disputeRepository.save(dispute));
    }

    @Transactional(readOnly = true)
    public List<DisputeResponseDto> getProjectDisputes(UUID projectId) {
        return disputeRepository.findByProject_IdOrderByCreatedAtDesc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DisputeResponseDto> getAllOpenDisputes() {
        return disputeRepository.findAll().stream()
                .filter(d -> d.getStatus() == DisputeStatus.OPEN || d.getStatus() == DisputeStatus.UNDER_REVIEW)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DisputeResponseDto resolveDispute(UUID disputeId, DisputeResolveRequestDto dto, UUID supervisorId) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));
        User supervisor = userRepository.findById(supervisorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DisputeStatus resolved = switch (dto.getResolution().toUpperCase()) {
            case "CONTRACTOR" -> DisputeStatus.RESOLVED_CONTRACTOR;
            case "COMPROMISE"  -> DisputeStatus.RESOLVED_COMPROMISE;
            default            -> DisputeStatus.RESOLVED_CUSTOMER;
        };

        dispute.setStatus(resolved);
        dispute.setResolutionComment(dto.getComment());
        dispute.setResolvedBy(supervisor);
        dispute.setResolvedAt(LocalDateTime.now());

        return mapToDto(disputeRepository.save(dispute));
    }

    private DisputeResponseDto mapToDto(Dispute d) {
        return DisputeResponseDto.builder()
                .id(d.getId())
                .projectId(d.getProject().getId())
                .projectTitle(d.getProject().getTitle())
                .reason(d.getReason())
                .status(d.getStatus())
                .createdAt(d.getCreatedAt())
                .resolvedAt(d.getResolvedAt())
                .resolutionComment(d.getResolutionComment())
                .openedBy(d.getInitiator().getId())
                .openedByName(d.getInitiator().getFullName())
                .resolvedBy(d.getResolvedBy() != null ? d.getResolvedBy().getId() : null)
                .build();
    }
}
