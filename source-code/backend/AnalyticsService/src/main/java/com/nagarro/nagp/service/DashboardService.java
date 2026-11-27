package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DashboardResponse;

import java.time.LocalDate;

public interface DashboardService {

    DashboardResponse getDashboard(
            LocalDate startDate,
            LocalDate endDate,
            UserPrincipal principal
    );
}
