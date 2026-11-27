package com.nagarro.nagp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.UUID;

public record ActivityEventRequest(
        @NotNull UUID activityLogId,
        @NotNull UUID tenantId,
        @NotNull UUID userId,
        @NotNull UUID habitId,
        @NotNull @Positive Integer actualValue,
        @NotNull LocalDate activityDate
) {
}
