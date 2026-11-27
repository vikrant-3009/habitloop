package com.nagarro.nagp.dto;

import java.time.LocalDate;

public record DailyTrendResponse(
        LocalDate activityDate,
        Integer totalValue,
        Integer activityCount
) {
}
