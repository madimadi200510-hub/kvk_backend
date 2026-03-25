package com.kvk.backend.service.admin;

import com.kvk.backend.dto.admin.AnalyticsSummaryDto;
import com.kvk.backend.model.dispute.Dispute;
import com.kvk.backend.model.finance.WalletEntry;
import com.kvk.backend.model.finance.WalletEntryType;
import com.kvk.backend.model.project.Project;
import com.kvk.backend.repository.project.ProjectRepository;
import com.kvk.backend.auth.repository.UserRepository;
import com.kvk.backend.repository.dispute.DisputeRepository;
import com.kvk.backend.repository.finance.WalletEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final DisputeRepository disputeRepository;
    private final WalletEntryRepository walletEntryRepository;

    public AnalyticsSummaryDto getSummary() {
        long targetUsersCount = userRepository.count();
        long activeProjectsCount = projectRepository.count();
        long openDisputesCount = disputeRepository.count();

        return AnalyticsSummaryDto.builder()
                .targetUsersCount(targetUsersCount)
                .activeProjectsCount(activeProjectsCount)
                .totalRevenue(0.0)
                .openDisputesCount(openDisputesCount)
                .build();
    }

    public List<Map<String, Object>> getKpis() {
        long usersCount = userRepository.count();
        long projectsCount = projectRepository.count();
        long disputesCount = disputeRepository.count();
        double totalRevenue = walletEntryRepository.findAll().stream()
                .filter(e -> e.getType() == WalletEntryType.EARNED)
                .mapToDouble(WalletEntry::getAmount)
                .sum();

        List<Map<String, Object>> kpis = new ArrayList<>();
        Map<String, Object> users = new HashMap<>();
        users.put("label", "Пользователи");
        users.put("value", String.valueOf(usersCount));
        users.put("sub", "Зарегистрировано");
        kpis.add(users);

        Map<String, Object> projects = new HashMap<>();
        projects.put("label", "Проекты");
        projects.put("value", String.valueOf(projectsCount));
        projects.put("sub", "На платформе");
        kpis.add(projects);

        Map<String, Object> disputes = new HashMap<>();
        disputes.put("label", "Споры");
        disputes.put("value", String.valueOf(disputesCount));
        disputes.put("sub", "Открытых");
        kpis.add(disputes);

        Map<String, Object> revenue = new HashMap<>();
        revenue.put("label", "Оборот платформы");
        revenue.put("value", formatAmount(totalRevenue));
        revenue.put("sub", "Всего");
        kpis.add(revenue);

        return kpis;
    }

    public List<Map<String, Object>> getRevenueChart() {
        LocalDateTime since = LocalDateTime.now().minusDays(29);
        List<WalletEntry> entries = walletEntryRepository.findAll().stream()
                .filter(e -> e.getType() == WalletEntryType.EARNED
                        && e.getCreatedAt() != null
                        && !e.getCreatedAt().isBefore(since))
                .collect(Collectors.toList());

        Map<Integer, Double> byDay = new TreeMap<>();
        for (int d = 1; d <= 30; d++) {
            byDay.put(d, 0.0);
        }
        for (WalletEntry e : entries) {
            long dayOffset = java.time.temporal.ChronoUnit.DAYS.between(
                    since.toLocalDate(), e.getCreatedAt().toLocalDate());
            int day = (int) dayOffset + 1;
            if (day >= 1 && day <= 30) {
                byDay.merge(day, e.getAmount(), Double::sum);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : byDay.entrySet()) {
            Map<String, Object> point = new HashMap<>();
            point.put("day", entry.getKey());
            point.put("value", entry.getValue());
            result.add(point);
        }
        return result;
    }

    public Map<String, Integer> getProjectsByCity() {
        List<Project> projects = projectRepository.findAll();
        Map<String, Integer> byCity = new LinkedHashMap<>();
        for (Project p : projects) {
            if (p.getCity() != null) {
                byCity.merge(p.getCity().name(), 1, Integer::sum);
            }
        }
        return byCity;
    }

    public List<Map<String, Object>> getRecentActivity() {
        List<Map<String, Object>> activities = new ArrayList<>();

        disputeRepository.findAll().stream()
                .filter(d -> d.getCreatedAt() != null)
                .sorted(Comparator.comparing(Dispute::getCreatedAt).reversed())
                .limit(3)
                .forEach(d -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("icon", "dispute");
                    item.put("text", "Новый спор: " + (d.getProject() != null ? d.getProject().getTitle() : ""));
                    item.put("time", d.getCreatedAt().toString());
                    activities.add(item);
                });

        projectRepository.findAll().stream()
                .filter(p -> p.getCreatedAt() != null)
                .sorted(Comparator.comparing(Project::getCreatedAt).reversed())
                .limit(3)
                .forEach(p -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("icon", "project");
                    item.put("text", "Новый проект: " + p.getTitle());
                    item.put("time", p.getCreatedAt().toString());
                    activities.add(item);
                });

        activities.sort(Comparator.comparing(a -> a.get("time").toString(), Comparator.reverseOrder()));
        return activities.stream().limit(8).collect(Collectors.toList());
    }

    private String formatAmount(double amount) {
        if (amount >= 1_000_000) {
            return String.format("₸%.1fМ", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format("₸%.0fК", amount / 1_000);
        }
        return String.format("₸%.0f", amount);
    }
}
