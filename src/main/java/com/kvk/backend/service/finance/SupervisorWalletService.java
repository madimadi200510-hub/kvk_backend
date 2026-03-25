package com.kvk.backend.service.finance;

import com.kvk.backend.dto.finance.SupervisorEarningEntryDto;
import com.kvk.backend.dto.finance.WalletSummaryDto;
import com.kvk.backend.model.stage.ProjectStage;
import com.kvk.backend.model.stage.StageStatus;
import com.kvk.backend.repository.stage.ProjectStageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupervisorWalletService {

    private static final double COMMISSION_RATE = 0.03;

    private final ProjectStageRepository stageRepository;

    @Transactional(readOnly = true)
    public WalletSummaryDto getSummary() {
        List<ProjectStage> completed = stageRepository.findByStatus(StageStatus.COMPLETED);
        List<ProjectStage> inReview  = stageRepository.findByStatus(StageStatus.REVIEW);

        double earned   = sum(completed);
        double escrowed = sum(inReview);

        return WalletSummaryDto.builder()
                .earned(earned)
                .escrowed(escrowed)
                .available(earned)
                .build();
    }

    @Transactional(readOnly = true)
    public List<SupervisorEarningEntryDto> getHistory() {
        return stageRepository.findByStatus(StageStatus.COMPLETED).stream()
                .filter(s -> s.getAmount() != null && s.getAmount() > 0)
                .map(s -> SupervisorEarningEntryDto.builder()
                        .stageId(s.getId())
                        .stageTitle(s.getTitle())
                        .projectTitle(s.getProject().getTitle())
                        .stageAmount(s.getAmount())
                        .commission(s.getAmount() * COMMISSION_RATE)
                        .build())
                .collect(Collectors.toList());
    }

    private double sum(List<ProjectStage> stages) {
        return stages.stream()
                .filter(s -> s.getAmount() != null)
                .mapToDouble(s -> s.getAmount() * COMMISSION_RATE)
                .sum();
    }
}
