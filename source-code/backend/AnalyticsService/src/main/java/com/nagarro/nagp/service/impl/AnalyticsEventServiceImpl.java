package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.dto.ActivityEventRequest;
import com.nagarro.nagp.dto.AnalyticsEventResponse;
import com.nagarro.nagp.repository.DailyActivityAnalyticsRepository;
import com.nagarro.nagp.repository.ProcessedActivityEventRepository;
import com.nagarro.nagp.service.AnalyticsEventService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsEventServiceImpl implements AnalyticsEventService {

    private final DailyActivityAnalyticsRepository analyticsRepository;
    private final ProcessedActivityEventRepository processedEventRepository;

    public AnalyticsEventServiceImpl(
            DailyActivityAnalyticsRepository analyticsRepository,
            ProcessedActivityEventRepository processedEventRepository
    ) {
        this.analyticsRepository = analyticsRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Override
    @Transactional
    public AnalyticsEventResponse processActivityEvent(
            ActivityEventRequest request
    ) {
        int inserted = processedEventRepository.markAsProcessed(
                request.activityLogId()
        );

        if (inserted == 0) {
            return new AnalyticsEventResponse(
                    "DUPLICATE",
                    "Activity event has already been processed"
            );
        }

        analyticsRepository.updateDailyAggregate(
                request.tenantId(),
                request.userId(),
                request.habitId(),
                request.activityDate(),
                request.actualValue()
        );

        return new AnalyticsEventResponse(
                "PROCESSED",
                "Analytics aggregate updated successfully"
        );
    }
}
