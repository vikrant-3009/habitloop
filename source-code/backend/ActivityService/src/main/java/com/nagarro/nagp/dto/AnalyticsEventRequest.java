package com.nagarro.nagp.dto;

import java.time.LocalDate;
import java.util.UUID;

public record AnalyticsEventRequest(
        UUID activityLogId,
        UUID tenantId,
        UUID userId,
        UUID habitId,
        Integer actualValue,
        LocalDate activityDate
) {
}
