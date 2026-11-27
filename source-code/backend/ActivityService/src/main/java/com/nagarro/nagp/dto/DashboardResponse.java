package com.nagarro.nagp.dto;

import java.util.List;

public record DashboardResponse(
        long totalActiveHabits,
        long activitiesToday,
        long activitiesThisWeek,
        List<HabitSummaryResponse> habitSummaries
) {
}
