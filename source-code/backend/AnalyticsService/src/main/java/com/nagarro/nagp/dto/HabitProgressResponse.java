package com.nagarro.nagp.dto;

import java.util.UUID;

public record HabitProgressResponse(
        UUID habitId,
        Integer totalValue,
        Integer activityCount
) {
}
