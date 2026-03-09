package com.kvk.backend.service.admin;

import com.kvk.backend.dto.admin.AnalyticsSummaryDto;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.repository.dispute.DisputeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final DisputeRepository disputeRepository;

    public AnalyticsSummaryDto getSummary() {
        long targetUsersCount = userRepository.count();
        long activeProjectsCount = projectRepository.count(); // TODO: Add specific status logic later
        long openDisputesCount = disputeRepository.count();

        return AnalyticsSummaryDto.builder()
                .targetUsersCount(targetUsersCount)
                .activeProjectsCount(activeProjectsCount)
                .totalRevenue(0.0) // Requires complex SQL sum across wallets
                .openDisputesCount(openDisputesCount)
                .build();
    }
}
