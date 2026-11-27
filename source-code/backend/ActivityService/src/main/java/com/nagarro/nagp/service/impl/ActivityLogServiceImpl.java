package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ActivityLogResponse;
import com.nagarro.nagp.dto.ExternalActivityLogRequest;
import com.nagarro.nagp.dto.LogActivityRequest;
import com.nagarro.nagp.entity.ActivityLog;
import com.nagarro.nagp.entity.Habit;
import com.nagarro.nagp.repository.ActivityLogRepository;
import com.nagarro.nagp.repository.HabitRepository;
import com.nagarro.nagp.service.ActivityLogService;
import com.nagarro.nagp.service.AnalyticsClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final HabitRepository habitRepository;
    private final AnalyticsClient analyticsClient;

    public ActivityLogServiceImpl(
            ActivityLogRepository activityLogRepository,
            HabitRepository habitRepository,
            AnalyticsClient analyticsClient) {
        this.activityLogRepository = activityLogRepository;
        this.habitRepository = habitRepository;
        this.analyticsClient = analyticsClient;
    }

    @Override
    @Transactional
    public ActivityLogResponse logActivity(
            UUID habitId,
            LogActivityRequest request,
            UserPrincipal principal) {

        Habit habit = habitRepository
                .findByHabitIdAndTenantIdAndUserId(
                        habitId,
                        principal.tenantId(),
                        principal.userId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found")
                );

        if (!"ACTIVE".equalsIgnoreCase(habit.getStatus())) {
            throw new IllegalArgumentException("Cannot log activity for an inactive habit");
        }

        ActivityLog activityLog = ActivityLog.builder()
                .tenantId(principal.tenantId())
                .userId(principal.userId())
                .habitId(habit.getHabitId())
                .actualValue(request.actualValue())
                .activityDate(request.activityDate())
                .source("MANUAL")
                .build();

        ActivityLog savedLog = activityLogRepository.save(activityLog);

        analyticsClient.publishActivity(savedLog);

        return toResponse(savedLog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> getHabitLogs(
            UUID habitId,
            UserPrincipal principal) {

        habitRepository.findByHabitIdAndTenantIdAndUserId(
                habitId,
                principal.tenantId(),
                principal.userId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Habit not found")
        );

        return activityLogRepository
                .findAllByTenantIdAndUserIdAndHabitIdOrderByActivityDateDesc(
                        principal.tenantId(),
                        principal.userId(),
                        habitId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLogResponse> getMyLogs(UserPrincipal principal) {

        return activityLogRepository
                .findAllByTenantIdAndUserIdOrderByActivityDateDesc(
                        principal.tenantId(),
                        principal.userId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ActivityLogResponse logExternalActivity(
            ExternalActivityLogRequest request
    ) {
        Habit habit = habitRepository
                .findByHabitIdAndTenantIdAndUserId(
                        request.habitId(),
                        request.tenantId(),
                        request.userId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Habit not found for this user"
                        )
                );

        if (!"ACTIVE".equals(habit.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot log activity for an inactive habit"
            );
        }

        ActivityLog activityLog = ActivityLog.builder()
                .tenantId(request.tenantId())
                .userId(request.userId())
                .habitId(request.habitId())
                .actualValue(request.actualValue())
                .activityDate(request.activityDate())
                .source("FITBIT")
                .build();

        ActivityLog savedLog = activityLogRepository.save(activityLog);

        analyticsClient.publishActivity(savedLog);

        return toResponse(savedLog);
    }

    private ActivityLogResponse toResponse(ActivityLog log) {
        return new ActivityLogResponse(
                log.getLogId(),
                log.getHabitId(),
                log.getActualValue(),
                log.getActivityDate(),
                log.getSource(),
                log.getCreatedAt()
        );
    }
}
