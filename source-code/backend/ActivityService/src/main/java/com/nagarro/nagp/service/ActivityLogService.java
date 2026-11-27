package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ActivityLogResponse;
import com.nagarro.nagp.dto.ExternalActivityLogRequest;
import com.nagarro.nagp.dto.LogActivityRequest;

import java.util.List;
import java.util.UUID;

public interface ActivityLogService {

    ActivityLogResponse logActivity(
            java.util.UUID habitId,
            LogActivityRequest request,
            UserPrincipal principal);

    List<ActivityLogResponse> getHabitLogs(
            UUID habitId,
            UserPrincipal principal);

    List<ActivityLogResponse> getMyLogs(UserPrincipal principal);

    ActivityLogResponse logExternalActivity(
            ExternalActivityLogRequest request
    );
}
