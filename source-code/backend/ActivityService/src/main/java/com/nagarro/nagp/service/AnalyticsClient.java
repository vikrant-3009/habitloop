package com.nagarro.nagp.service;

import com.nagarro.nagp.entity.ActivityLog;

public interface AnalyticsClient {

    void publishActivity(ActivityLog activityLog);
}
