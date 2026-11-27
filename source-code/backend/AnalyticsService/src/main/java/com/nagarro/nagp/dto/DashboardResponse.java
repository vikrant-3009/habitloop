package com.nagarro.nagp.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        LocalDate startDate,
        LocalDate endDate,
        Integer totalActivityValue,
        Integer totalActivityCount,
        Integer currentStreak,
        List<DailyTrendResponse> dailyTrends,
        List<HabitProgressResponse> habitProgress
) {
}
