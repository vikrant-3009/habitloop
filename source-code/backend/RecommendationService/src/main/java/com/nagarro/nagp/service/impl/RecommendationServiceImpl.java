package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.client.AnalyticsClient;
import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.DailyTrendResponse;
import com.nagarro.nagp.dto.DashboardResponse;
import com.nagarro.nagp.dto.RecommendationResponse;
import com.nagarro.nagp.entity.Recommendation;
import com.nagarro.nagp.repository.RecommendationRepository;
import com.nagarro.nagp.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final AnalyticsClient analyticsClient;

    public RecommendationServiceImpl(
            RecommendationRepository recommendationRepository,
            AnalyticsClient analyticsClient
    ) {
        this.recommendationRepository = recommendationRepository;
        this.analyticsClient = analyticsClient;
    }

    @Override
    @Transactional
    public List<RecommendationResponse> generateRecommendations(
            String authorizationHeader,
            UserPrincipal principal
    ) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        DashboardResponse dashboard = analyticsClient.getDashboard(
                authorizationHeader,
                startDate,
                endDate
        );

        if (dashboard == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to retrieve activity analytics"
            );
        }

        int totalActivityCount = dashboard.totalActivityCount() == null
                ? 0
                : dashboard.totalActivityCount();

        long activeDays = dashboard.dailyTrends() == null
                ? 0
                : dashboard.dailyTrends().stream()
                .filter(this::hasActivity)
                .map(DailyTrendResponse::activityDate)
                .distinct()
                .count();

        String type;
        String message;

        if (totalActivityCount == 0) {
            type = "GET_STARTED";
            message = "You haven't recorded any activity in the last 7 days. "
                    + "Start with one small, achievable activity today.";

        } else if (activeDays < 3) {
            type = "CONSISTENCY";
            message = "You've recorded activities on fewer than 3 days "
                    + "this week. Try following a consistent schedule "
                    + "on at least 3 days each week.";

        } else {
            type = "MAINTAIN_PROGRESS";
            message = "Great progress! You've been active on "
                    + activeDays
                    + " days this week. Keep maintaining your routine.";
        }

        saveIfNotAlreadyActive(
                principal.tenantId(),
                principal.userId(),
                type,
                message
        );

        return getActiveRecommendations(principal);
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> getActiveRecommendations(
            UserPrincipal principal
    ) {
        return recommendationRepository
                .findAllByTenantIdAndUserIdAndStatusOrderByCreatedAtDesc(
                        principal.tenantId(),
                        principal.userId(),
                        "ACTIVE"
                )
                .stream()
                .map(RecommendationResponse::from)
                .toList();
    }

    @Transactional
    public void dismissRecommendation(
            UUID recommendationId,
            UserPrincipal principal
    ) {

        Recommendation recommendation = recommendationRepository
                .findByRecommendationIdAndTenantIdAndUserId(
                        recommendationId,
                        principal.tenantId(),
                        principal.userId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recommendation not found"
                ));

        if ("DISMISSED".equals(recommendation.getStatus())) {
            return;
        }

        recommendation.setStatus("DISMISSED");
        recommendationRepository.save(recommendation);
    }

    private boolean hasActivity(DailyTrendResponse trend) {
        return trend.activityCount() != null
                && trend.activityCount() > 0;
    }

    private void saveIfNotAlreadyActive(
            UUID tenantId,
            UUID userId,
            String type,
            String message
    ) {
        List<Recommendation> existingRecommendations =
                recommendationRepository
                        .findAllByTenantIdAndUserIdAndStatusOrderByCreatedAtDesc(
                                tenantId,
                                userId,
                                "ACTIVE"
                        );

        boolean alreadyExists = existingRecommendations.stream()
                .anyMatch(recommendation ->
                        recommendation.getType().equals(type)
                );

        if (alreadyExists) {
            return;
        }

        Recommendation recommendation = Recommendation.builder()
                .tenantId(tenantId)
                .userId(userId)
                .type(type)
                .message(message)
                .status("ACTIVE")
                .build();

        recommendationRepository.save(recommendation);
    }
}
