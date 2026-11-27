package com.nagarro.nagp.service;

import com.nagarro.nagp.dto.ActivityEventRequest;
import com.nagarro.nagp.dto.AnalyticsEventResponse;

public interface AnalyticsEventService {

    AnalyticsEventResponse processActivityEvent(ActivityEventRequest request);
}
