package com.kvk.backend.service.stage;

import com.kvk.backend.dto.stage.StageRejectRequestDto;
import com.kvk.backend.dto.stage.StageResponseDto;
import com.kvk.backend.model.project.Project;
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

        @Transactional
        public StageResponseDto submitForReview(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setStatus(StageStatus.REVIEW);
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto approveStage(Long stageId) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setStatus(StageStatus.COMPLETED);
                stage.setApprovedBySupervisor(true);
                return mapToDto(stageRepository.save(stage));
        }

        @Transactional
        public StageResponseDto rejectStage(Long stageId, StageRejectRequestDto dto) {
                ProjectStage stage = stageRepository.findById(stageId)
                                .orElseThrow(() -> new RuntimeException("Stage not found"));
                stage.setStatus(StageStatus.IN_PROGRESS);
                // Note: dto.getComment() can be saved to a dispute or notification entity
                // handling the rejection reason
                return mapToDto(stageRepository.save(stage));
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
                                .order(stage.getStageOrder())
                                .amount(stage.getAmount())
                                .build();
        }
}
