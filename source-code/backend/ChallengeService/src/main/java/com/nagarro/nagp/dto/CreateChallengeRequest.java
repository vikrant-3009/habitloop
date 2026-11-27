package com.nagarro.nagp.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateChallengeRequest(
        @NotBlank
        @Size(max = 150)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull
        @Min(1)
        Integer target,

        @NotBlank
        @Size(max = 50)
        String unit,

        @NotBlank
        @Pattern(regexp = "PUBLIC|PRIVATE",
                message = "Visibility must be PUBLIC or PRIVATE")
        String visibility,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate
) {
}
