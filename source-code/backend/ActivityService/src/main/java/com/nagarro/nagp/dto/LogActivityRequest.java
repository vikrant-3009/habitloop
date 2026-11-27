package com.nagarro.nagp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LogActivityRequest(

        @NotNull(message = "Actual value is required")
        @Min(value = 1, message = "Actual value must be greater than zero")
        Integer actualValue,

        @NotNull(message = "Activity date is required")
        LocalDate activityDate
) {
}
