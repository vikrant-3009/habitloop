package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.RecommendationResponse;

import java.util.List;
import java.util.UUID;

public interface RecommendationService {

    List<RecommendationResponse> generateRecommendations(
            String authorizationHeader,
            UserPrincipal principal
    );

    List<RecommendationResponse> getActiveRecommendations(
            UserPrincipal principal
    );

    void dismissRecommendation(
            UUID recommendationId,
            UserPrincipal principal
    );
}
