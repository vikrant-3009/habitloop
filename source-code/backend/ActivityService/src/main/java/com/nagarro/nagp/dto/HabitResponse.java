package com.nagarro.nagp.dto;

import java.time.Instant;
import java.util.UUID;

public record HabitResponse(
        UUID habitId,
        String name,
        String description,
        String frequency,
        Integer target,
        String unit,
        String status,
        Instant createdAt
) {
}
