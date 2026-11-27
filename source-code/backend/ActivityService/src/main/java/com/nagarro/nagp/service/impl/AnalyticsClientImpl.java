package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.dto.AnalyticsEventRequest;
import com.nagarro.nagp.entity.ActivityLog;
import com.nagarro.nagp.service.AnalyticsClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AnalyticsClientImpl implements AnalyticsClient {

    private static final Logger logger =
            LoggerFactory.getLogger(AnalyticsClientImpl.class);

    private final RestClient restClient;
    private final String analyticsServiceUrl;
    private final String internalServiceToken;

    public AnalyticsClientImpl(
            RestClient analyticsServiceRestClient,
            @Value("${app.analytics-service.base-url}") String analyticsServiceUrl,
            @Value("${app.internal.service-token}") String internalServiceToken
    ) {
        this.restClient = analyticsServiceRestClient;
        this.analyticsServiceUrl = analyticsServiceUrl;
        this.internalServiceToken = internalServiceToken;
    }

    public void publishActivity(ActivityLog activityLog) {

        AnalyticsEventRequest request = new AnalyticsEventRequest(
                activityLog.getLogId(),
                activityLog.getTenantId(),
                activityLog.getUserId(),
                activityLog.getHabitId(),
                activityLog.getActualValue(),
                activityLog.getActivityDate()
        );

        logger.info(
                "Publishing activity log {} to Analytics Service",
                activityLog.getLogId()
        );

        restClient.post()
                .uri(analyticsServiceUrl + "/internal/analytics/activities")
                .header("X-Internal-Service-Token", internalServiceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();

        logger.info(
                "Activity log {} successfully published to Analytics Service",
                activityLog.getLogId()
        );
    }
}
