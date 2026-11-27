package com.nagarro.nagp.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ActivityLogResponse(
        UUID logId,
        UUID habitId,
        Integer actualValue,
        LocalDate activityDate,
        String source,
        Instant createdAt
) {
}
