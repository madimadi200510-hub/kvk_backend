package com.kvk.backend.service.report;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kvk.backend.dto.report.*;
import com.kvk.backend.model.minio.MinioFile;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.model.report.*;
import com.kvk.backend.model.stage.ProjectStage;
import com.kvk.backend.model.stage.ProjectStageChecklist;
import com.kvk.backend.repository.MinioFileRepository;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.repository.report.DailyReportRepository;
import com.kvk.backend.repository.report.ReportChecklistItemRepository;
import com.kvk.backend.repository.stage.ProjectStageChecklistRepository;
import com.kvk.backend.repository.stage.ProjectStageRepository;
import com.kvk.backend.auth.model.user.User;
import com.kvk.backend.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DailyReportRepository reportRepository;
    private final ProjectRepository projectRepository;
    private final ProjectStageRepository stageRepository;
    private final UserRepository userRepository;
    private final MinioFileRepository minioFileRepository;
    private final ProjectStageChecklistRepository stageChecklistRepository;
    private final ReportChecklistItemRepository reportChecklistItemRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ReportResponseDto submitReport(UUID projectId, UUID contractorId, ReportCreateRequestDto dto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        User contractor = userRepository.findById(contractorId)
                .orElseThrow(() -> new RuntimeException("Contractor not found"));
        ProjectStage stage = stageRepository.findById(dto.getStageId())
                .orElseThrow(() -> new RuntimeException("Stage not found"));

        DailyReport report = DailyReport.builder()
                .project(project)
                .contractor(contractor)
                .stage(stage)
                .summaryText(dto.getSummary())
                .images(new ArrayList<>())
                .checklistItems(new ArrayList<>())
                .build();

        if (dto.getImageIds() != null) {
            for (Long fileId : dto.getImageIds()) {
                MinioFile mf = minioFileRepository.findById(fileId)
                        .orElseThrow(() -> new RuntimeException("Minio file not found"));
                report.getImages().add(DailyReportImage.builder()
                        .report(report)
                        .minioFile(mf)
                        .build());
            }
        }

        DailyReport savedReport = reportRepository.save(report);

        if (dto.getChecklist() != null) {
            for (ReportChecklistItemRequestDto itemDto : dto.getChecklist()) {
                ProjectStageChecklist checklistItem = stageChecklistRepository
                        .findById(itemDto.getProjectStageChecklistId())
                        .orElseThrow(() -> new RuntimeException("Checklist item not found"));

                ReportChecklistItem rci = ReportChecklistItem.builder()
                        .report(savedReport)
                        .checklistItem(checklistItem)
                        .status(ReportItemStatus.valueOf(itemDto.getStatus()))
                        .comment(itemDto.getComment())
                        .photos(new ArrayList<>())
                        .build();

                if (itemDto.getPhotoIds() != null) {
                    for (Long fileId : itemDto.getPhotoIds()) {
                        MinioFile mf = minioFileRepository.findById(fileId)
                                .orElseThrow(() -> new RuntimeException("Minio file not found"));
                        rci.getPhotos().add(ReportChecklistImage.builder()
                                .reportItem(rci)
                                .minioFile(mf)
                                .build());
                    }
                }
                reportChecklistItemRepository.save(rci);
            }
        }

        return mapToDto(savedReport);
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDto> getReportsForStage(Long stageId) {
        return reportRepository.findByStage_IdOrderByCreatedAtDesc(stageId).stream()
                .map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public ReportResponseDto approveReport(UUID reportId) {
        DailyReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        report.setStatus(ReportStatus.APPROVED);
        return mapToDto(reportRepository.save(report));
    }

    @Transactional
    public ReportResponseDto requestFix(UUID reportId, ReportCommentRequestDto dto) {
        DailyReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        report.setStatus(ReportStatus.REJECTED); // or NEEDS_FIX
        addCommentToReport(report, dto.getComment());
        return mapToDto(reportRepository.save(report));
    }

    @Transactional
    public ReportResponseDto addComment(UUID reportId, ReportCommentRequestDto dto) {
        DailyReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        addCommentToReport(report, dto.getComment());
        return mapToDto(reportRepository.save(report));
    }

    private void addCommentToReport(DailyReport report, String text) {
        try {
            List<ReportCustomerCommentDto> comments = parseComments(report.getCustomerComments());
            comments.add(new ReportCustomerCommentDto(text, LocalDateTime.now()));
            report.setCustomerComments(objectMapper.writeValueAsString(comments));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize comments", e);
        }
    }

    private List<ReportCustomerCommentDto> parseComments(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<ReportCustomerCommentDto>>() {
            });
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    private ReportResponseDto mapToDto(DailyReport report) {
        List<ReportChecklistItemDto> checklist = report.getChecklistItems() != null ? report.getChecklistItems()
                .stream().map(item -> ReportChecklistItemDto.builder()
                        .label(item.getChecklistItem().getTemplate().getTitle())
                        .isDone(item.getStatus() == ReportItemStatus.COMPLETED)
                        .build())
                .collect(Collectors.toList()) : new ArrayList<>();

        List<Long> imageIds = report.getImages() != null
                ? report.getImages().stream().map(img -> img.getMinioFile().getId()).collect(Collectors.toList())
                : new ArrayList<>();

        return ReportResponseDto.builder()
                .id(report.getId())
                .projectId(report.getProject().getId())
                .stageId(report.getStage().getId())
                .stageTitle(report.getStage().getTitle())
                .summary(report.getSummaryText())
                .imageIds(imageIds)
                .checklist(checklist)
                .status(report.getStatus())
                .customerComments(parseComments(report.getCustomerComments()))
                .createdAt(report.getCreatedAt())
                .build();
    }
}
