package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DashboardResponse;
import com.nagarro.nagp.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/activities/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {

        return dashboardService.getDashboard(principal);
    }
}
