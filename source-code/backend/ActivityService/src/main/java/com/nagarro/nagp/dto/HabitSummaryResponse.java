package com.nagarro.nagp.dto;

import java.util.UUID;

public record HabitSummaryResponse(
        UUID habitId,
        String habitName,
        Integer target,
        String unit,
        Integer todayValue,
        int currentStreak
) {
}
