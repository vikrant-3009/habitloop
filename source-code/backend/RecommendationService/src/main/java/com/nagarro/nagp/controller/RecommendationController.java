package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.RecommendationResponse;
import com.nagarro.nagp.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService
    ) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<RecommendationResponse>> generateRecommendations(
            @RequestHeader("Authorization") String authorizationHeader,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                recommendationService.generateRecommendations(
                        authorizationHeader,
                        principal
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @AuthenticationPrincipal UserPrincipal principal
    ) {

        return ResponseEntity.ok(
                recommendationService.getActiveRecommendations(principal)
        );
    }

    @PatchMapping("/{recommendationId}/dismiss")
    public ResponseEntity<Void> dismissRecommendation(
            @PathVariable UUID recommendationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {

        recommendationService.dismissRecommendation(
                recommendationId,
                principal
        );

        return ResponseEntity.noContent().build();
    }
}
