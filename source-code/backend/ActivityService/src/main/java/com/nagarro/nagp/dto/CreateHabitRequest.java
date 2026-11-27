package com.nagarro.nagp.dto;

import jakarta.validation.constraints.*;

public record CreateHabitRequest(

        @NotBlank(message = "Habit name is required")
        @Size(max = 150, message = "Habit name cannot exceed 150 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotBlank(message = "Frequency is required")
        @Pattern(
                regexp = "DAILY|WEEKLY",
                message = "Frequency must be DAILY or WEEKLY"
        )
        String frequency,

        @NotNull(message = "Target is required")
        @Min(value = 1, message = "Target must be at least 1")
        Integer target,

        @NotBlank(message = "Unit is required")
        @Size(max = 50)
        String unit
) {
}
