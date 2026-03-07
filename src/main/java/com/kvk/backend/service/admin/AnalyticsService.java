package com.kvk.backend.service.admin;

import com.kvk.backend.dto.admin.AnalyticsSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    // TODO: In a real implementation, inject repositories to aggregate counts.
    // Example: projectRepository.countByStatus(...), userRepository.count(...)

    public AnalyticsSummaryDto getSummary() {
        return AnalyticsSummaryDto.builder()
                .targetUsersCount(500L)
                .activeProjectsCount(120L)
                .totalRevenue(5500000.0)
                .openDisputesCount(3L)
                .build();
    }
}
