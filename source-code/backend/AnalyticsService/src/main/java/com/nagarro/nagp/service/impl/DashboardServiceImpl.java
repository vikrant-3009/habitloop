package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DailyTrendResponse;
import com.nagarro.nagp.dto.DashboardResponse;
import com.nagarro.nagp.dto.HabitProgressResponse;
import com.nagarro.nagp.entity.DailyActivityAnalytics;
import com.nagarro.nagp.repository.DailyActivityAnalyticsRepository;
import com.nagarro.nagp.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final DailyActivityAnalyticsRepository analyticsRepository;

    public DashboardServiceImpl(
            DailyActivityAnalyticsRepository analyticsRepository
    ) {
        this.analyticsRepository = analyticsRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(
            LocalDate startDate,
            LocalDate endDate,
            UserPrincipal principal
    ) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid dashboard date range");
        }

        List<DailyActivityAnalytics> allRecords =
                analyticsRepository.findAllByTenantIdAndUserIdOrderByActivityDateDesc(
                        principal.tenantId(),
                        principal.userId()
                );

        List<DailyActivityAnalytics> rangeRecords = allRecords.stream()
                .filter(record ->
                        !record.getActivityDate().isBefore(startDate)
                                && !record.getActivityDate().isAfter(endDate)
                )
                .toList();

        int totalValue = rangeRecords.stream()
                .mapToInt(DailyActivityAnalytics::getTotalValue)
                .sum();

        int totalCount = rangeRecords.stream()
                .mapToInt(DailyActivityAnalytics::getActivityCount)
                .sum();

        List<DailyTrendResponse> dailyTrends = rangeRecords.stream()
                .collect(Collectors.groupingBy(
                        DailyActivityAnalytics::getActivityDate,
                        Collectors.toList()
                ))
                .entrySet()
                .stream()
                .map(entry -> new DailyTrendResponse(
                        entry.getKey(),
                        entry.getValue().stream()
                                .mapToInt(DailyActivityAnalytics::getTotalValue)
                                .sum(),
                        entry.getValue().stream()
                                .mapToInt(DailyActivityAnalytics::getActivityCount)
                                .sum()
                ))
                .sorted(Comparator.comparing(DailyTrendResponse::activityDate))
                .toList();

        Map<UUID, List<DailyActivityAnalytics>> habitGroups =
                rangeRecords.stream().collect(Collectors.groupingBy(
                        DailyActivityAnalytics::getHabitId
                ));

        List<HabitProgressResponse> habitProgress = habitGroups.entrySet()
                .stream()
                .map(entry -> new HabitProgressResponse(
                        entry.getKey(),
                        entry.getValue().stream()
                                .mapToInt(DailyActivityAnalytics::getTotalValue)
                                .sum(),
                        entry.getValue().stream()
                                .mapToInt(DailyActivityAnalytics::getActivityCount)
                                .sum()
                ))
                .toList();

        int currentStreak = calculateCurrentStreak(allRecords);

        return new DashboardResponse(
                startDate,
                endDate,
                totalValue,
                totalCount,
                currentStreak,
                dailyTrends,
                habitProgress
        );
    }

    private int calculateCurrentStreak(List<DailyActivityAnalytics> records) {
        if (records.isEmpty()) {
            return 0;
        }

        List<LocalDate> activityDates = records.stream()
                .map(DailyActivityAnalytics::getActivityDate)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        LocalDate today = LocalDate.now();
        LocalDate expectedDate = activityDates.getFirst();

        // A streak remains active if the latest activity was today or yesterday.
        if (expectedDate.isBefore(today.minusDays(1))) {
            return 0;
        }

        int streak = 0;

        for (LocalDate date : activityDates) {
            if (!date.equals(expectedDate)) {
                break;
            }

            streak++;
            expectedDate = expectedDate.minusDays(1);
        }

        return streak;
    }
}
