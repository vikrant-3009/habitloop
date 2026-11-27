package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ActivityLogResponse;
import com.nagarro.nagp.dto.LogActivityRequest;
import com.nagarro.nagp.service.ActivityLogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @PostMapping("/habits/{habitId}/logs")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityLogResponse logActivity(
            @PathVariable UUID habitId,
            @Valid @RequestBody LogActivityRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return activityLogService.logActivity(
                habitId,
                request,
                principal
        );
    }

    @GetMapping("/habits/{habitId}/logs")
    public List<ActivityLogResponse> getHabitLogs(
            @PathVariable UUID habitId,
            @AuthenticationPrincipal UserPrincipal principal) {

        return activityLogService.getHabitLogs(
                habitId,
                principal
        );
    }

    @GetMapping("/logs")
    public List<ActivityLogResponse> getMyLogs(
            @AuthenticationPrincipal UserPrincipal principal) {

        return activityLogService.getMyLogs(principal);
    }
}
