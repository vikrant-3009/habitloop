package com.nagarro.nagp.dto;

import com.nagarro.nagp.entity.Recommendation;

import java.time.Instant;
import java.util.UUID;

public record RecommendationResponse(
        UUID recommendationId,
        UUID habitId,
        String type,
        String message,
        String status,
        Instant createdAt
) {
    public static RecommendationResponse from(Recommendation recommendation) {
        return new RecommendationResponse(
                recommendation.getRecommendationId(),
                recommendation.getHabitId(),
                recommendation.getType(),
                recommendation.getMessage(),
                recommendation.getStatus(),
                recommendation.getCreatedAt()
        );
    }
}
