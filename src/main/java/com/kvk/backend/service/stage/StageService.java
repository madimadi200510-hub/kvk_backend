package com.kvk.backend.service.stage;

import com.kvk.backend.dto.stage.ChecklistItemResponseDto;
import com.kvk.backend.dto.stage.ChecklistUpdateRequestDto;
import com.kvk.backend.dto.stage.StageRejectRequestDto;
import com.kvk.backend.dto.stage.StageResponseDto;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.model.project.ProjectStatus;
import com.kvk.backend.model.stage.ChecklistStatus;
import com.kvk.backend.model.stage.ProjectStage;
import com.kvk.backend.model.stage.StageChecklistTemplate;
import com.kvk.backend.model.stage.StageStatus;
import com.kvk.backend.model.stage.StageType;
import com.kvk.backend.model.stage.ProjectStageChecklist;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.repository.stage.ProjectStageChecklistRepository;
import com.kvk.backend.repository.stage.ProjectStageRepository;
import com.kvk.backend.repository.stage.StageChecklistTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StageService {

        private final ProjectStageRepository stageRepository;
        private final ProjectRepository projectRepository;
        private final StageChecklistTemplateRepository templateRepository;
        private final ProjectStageChecklistRepository stageChecklistRepository;

        @Transactional
        public void generateDefaultStagesForProject(UUID projectId) {
                Project project = projectRepository.findById(projectId)
                                .orElseThrow(() -> new RuntimeException("Project not found"));

                StageType[] defaultTypes = {
                                StageType.DEMOLITION,
                                StageType.ROUGH_WORK,
                                StageType.ELECTRICAL_PLUMBING,
                                StageType.FINISHING,
                                StageType.FINAL_INSPECTION
                };

                String[] defaultTitles = {
                                "Демонтаж",
                                "Черновые работы",
                                "Электрика и Сантехника",
                                "Чистовая отделка",
                                "Финальная приемка"
                };

                Double totalBudget = project.getBudgetMax() != null ? project.getBudgetMax() : project.getBudgetMin();
                Double stageAmount = totalBudget != null ? totalBudget / defaultTypes.length : 0.0;

                for (int i = 0; i < defaultTypes.length; i++) {
                        ProjectStage stage = ProjectStage.builder()
                                        .project(project)
                                        .title(defaultTitles[i])
                                        .stageOrder(i + 1)
                                        .amount(stageAmount)
                                        .status(StageStatus.PENDING)
                                        .build();

                        stage = stageRepository.save(stage);

                        List<StageChecklistTemplate> templates = templateRepository
                                        .findByStageTypeOrderByItemOrderAsc(defaultTypes[i]);
                        for (StageChecklistTemplate template : templates) {
                                ProjectStageChecklist checklist = ProjectStageChecklist.builder()
                                                .projectStage(stage)
                                                .template(template)
                                                .build();
                                stageChecklistRepository.save(checklist);
                        }
                }
        }

        @Transactional(readOnly = true)
        public List<StageResponseDto> getStagesForProject(UUID projectId) {
                return stageRepository.findByProject_IdOrderByStageOrderAsc(projectId)
                                .stream().map(this::mapToDto).collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public StageResponseDto getStageById(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                return mapToDto(stage);
        }

        @Transactional(readOnly = true)
        public List<StageResponseDto> getAllPendingReviewStages() {
                // Only return stages not yet approved by supervisor — approved ones await customer
                return stageRepository.findByStatusAndApprovedBySupervisorFalse(StageStatus.REVIEW)
                                .stream().map(this::mapToDto).collect(Collectors.toList());
        }

        @Transactional
        public StageResponseDto prepayStage(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setAdvancePaid(true);
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto startStage(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                if (!Boolean.TRUE.equals(stage.getAdvancePaid())) {
                        throw new RuntimeException("Advance payment required before starting this stage");
                }
                stage.setStatus(StageStatus.IN_PROGRESS);
                // Auto-transition project ACTIVE → IN_PROGRESS when first stage starts
                Project project = stage.getProject();
                if (project.getStatus() == ProjectStatus.ACTIVE) {
                        project.setStatus(ProjectStatus.IN_PROGRESS);
                        projectRepository.save(project);
                }
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto submitForReview(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setStatus(StageStatus.REVIEW);
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto approveStageBySupervisor(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                if (stage.getStatus() != StageStatus.REVIEW) {
                        throw new RuntimeException("Stage must be in REVIEW status to approve");
                }
                stage.setApprovedBySupervisor(true);
                if (Boolean.TRUE.equals(stage.getApprovedByCustomer())) {
                        stage.setStatus(StageStatus.COMPLETED);
                }
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto approveStageByCustomer(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                if (stage.getStatus() != StageStatus.REVIEW) {
                        throw new RuntimeException("Stage must be in REVIEW status to approve");
                }
                stage.setApprovedByCustomer(true);
                if (Boolean.TRUE.equals(stage.getApprovedBySupervisor())) {
                        stage.setStatus(StageStatus.COMPLETED);
                }
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto rejectStage(Long stageId, StageRejectRequestDto dto) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                // Reset both approval flags so the full dual-approval cycle restarts
                stage.setApprovedBySupervisor(false);
                stage.setApprovedByCustomer(false);
                stage.setStatus(StageStatus.IN_PROGRESS);
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional(readOnly = true)
        public List<ChecklistItemResponseDto> getChecklistsForStage(Long stageId) {
                return stageChecklistRepository.findByProjectStage_IdOrderByTemplate_ItemOrderAsc(stageId)
                                .stream().map(this::mapChecklistToDto).collect(Collectors.toList());
        }

        @Transactional
        public ChecklistItemResponseDto updateChecklistItem(Long checklistId, ChecklistUpdateRequestDto dto) {
                ProjectStageChecklist item = stageChecklistRepository.findById(checklistId)
                                .orElseThrow(() -> new RuntimeException("Checklist item not found"));
                item.setStatus(ChecklistStatus.valueOf(dto.getStatus().toUpperCase()));
                return mapChecklistToDto(stageChecklistRepository.save(item));
        }

        private ChecklistItemResponseDto mapChecklistToDto(ProjectStageChecklist item) {
                return ChecklistItemResponseDto.builder()
                                .id(item.getId())
                                .title(item.getTemplate().getTitle())
                                .category(item.getTemplate().getCategory())
                                .isRequired(item.getTemplate().getIsRequired())
                                .status(item.getStatus())
                                .build();
        }

        @Transactional
        public StageResponseDto releasePayment(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setPaymentReleased(true);
                return mapToDto(stageRepository.save(stage));
        }

        private StageResponseDto mapToDto(ProjectStage stage) {
                return StageResponseDto.builder()
                                .id(stage.getId())
                                .title(stage.getTitle())
                                .description(stage.getDescription())
                                .projectId(stage.getProject().getId())
                                .status(stage.getStatus())
                                .paymentReleased(stage.getPaymentReleased())
                                .approvedBySupervisor(stage.getApprovedBySupervisor())
                                .approvedByCustomer(stage.getApprovedByCustomer())
                                .advancePaid(stage.getAdvancePaid())
                                .order(stage.getStageOrder())
                                .amount(stage.getAmount())
                                .build();
        }
}
