package com.nagarro.nagp.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ActivityServiceRequest(
        UUID tenantId,
        UUID userId,
        UUID habitId,
        Integer actualValue,
        LocalDate activityDate
) {
}
