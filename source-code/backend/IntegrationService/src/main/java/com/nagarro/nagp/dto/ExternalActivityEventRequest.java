package com.nagarro.nagp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record ExternalActivityEventRequest(
        @NotBlank
        @Size(max = 255)
        String externalEventId,

        @NotBlank
        @Size(max = 255)
        String externalAccountId,

        @NotBlank
        @Size(max = 50)
        String eventType,

        @NotBlank
        @Size(max = 150)
        String activityName,

        @NotNull
        @Positive
        Integer actualValue,

        @NotNull
        LocalDate activityDate,

        @NotNull
        UUID habitId
) {
}
