package com.nagarro.nagp.client;

import com.nagarro.nagp.dto.DashboardResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class AnalyticsClient {

    private final RestClient analyticsRestClient;

    public AnalyticsClient(RestClient analyticsRestClient) {
        this.analyticsRestClient = analyticsRestClient;
    }

    public DashboardResponse getDashboard(
            String authorizationHeader,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return analyticsRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/analytics/dashboard")
                        .queryParam("startDate", startDate)
                        .queryParam("endDate", endDate)
                        .build()
                )
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(DashboardResponse.class);
    }
}
