package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DashboardResponse;
import com.nagarro.nagp.dto.HabitSummaryResponse;
import com.nagarro.nagp.entity.ActivityLog;
import com.nagarro.nagp.entity.Habit;
import com.nagarro.nagp.repository.ActivityLogRepository;
import com.nagarro.nagp.repository.HabitRepository;
import com.nagarro.nagp.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final HabitRepository habitRepository;
    private final ActivityLogRepository activityLogRepository;

    public DashboardServiceImpl(
            HabitRepository habitRepository,
            ActivityLogRepository activityLogRepository) {
        this.habitRepository = habitRepository;
        this.activityLogRepository = activityLogRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UserPrincipal principal) {

        UUID tenantId = principal.tenantId();
        UUID userId = principal.userId();

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);

        long totalActiveHabits =
                habitRepository.countByTenantIdAndUserIdAndStatus(
                        tenantId, userId, "ACTIVE"
                );

        List<Habit> habits =
                habitRepository.findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
                                tenantId, userId
                        ).stream()
                        .filter(habit -> "ACTIVE".equalsIgnoreCase(habit.getStatus()))
                        .toList();

        List<ActivityLog> todayLogs =
                activityLogRepository
                        .findAllByTenantIdAndUserIdAndActivityDate(
                                tenantId, userId, today
                        );

        List<ActivityLog> weekLogs =
                activityLogRepository
                        .findAllByTenantIdAndUserIdAndActivityDateBetween(
                                tenantId, userId, weekStart, today
                        );

        Map<UUID, Integer> todayValues = todayLogs.stream()
                .collect(Collectors.groupingBy(
                        ActivityLog::getHabitId,
                        Collectors.summingInt(ActivityLog::getActualValue)
                ));

        List<HabitSummaryResponse> habitSummaries =
                habits.stream()
                        .map(habit -> new HabitSummaryResponse(
                                habit.getHabitId(),
                                habit.getName(),
                                habit.getTarget(),
                                habit.getUnit(),
                                todayValues.getOrDefault(habit.getHabitId(), 0),
                                calculateCurrentStreak(habit, tenantId, userId, today)
                        ))
                        .toList();

        return new DashboardResponse(
                totalActiveHabits,
                todayLogs.size(),
                weekLogs.size(),
                habitSummaries
        );
    }

    private int calculateCurrentStreak(
            Habit habit,
            UUID tenantId,
            UUID userId,
            LocalDate today) {

        List<ActivityLog> logs =
                activityLogRepository
                        .findAllByTenantIdAndUserIdAndHabitIdOrderByActivityDateDesc(
                                tenantId, userId, habit.getHabitId()
                        );

        Map<LocalDate, Integer> dailyValues = logs.stream()
                .collect(Collectors.groupingBy(
                        ActivityLog::getActivityDate,
                        Collectors.summingInt(ActivityLog::getActualValue)
                ));

        LocalDate currentDate = today;

        if (!dailyValues.containsKey(currentDate)) {
            currentDate = today.minusDays(1);
        }

        int streak = 0;

        while (dailyValues.containsKey(currentDate)) {
            streak++;
            currentDate = currentDate.minusDays(1);
        }

        return streak;
    }
}
