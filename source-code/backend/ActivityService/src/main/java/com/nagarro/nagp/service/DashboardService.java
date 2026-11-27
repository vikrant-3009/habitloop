package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DashboardResponse;

public interface DashboardService {

    DashboardResponse getDashboard(UserPrincipal principal);
}
