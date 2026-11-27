package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ChallengeResponse;
import com.nagarro.nagp.dto.CreateChallengeRequest;
import com.nagarro.nagp.dto.ParticipantResponse;
import com.nagarro.nagp.service.ChallengeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    private static final Logger logger = LoggerFactory.getLogger(ChallengeController.class);

    private final ChallengeService challengeService;

    public ChallengeController(ChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChallengeResponse createChallenge(
            @Valid @RequestBody CreateChallengeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return challengeService.createChallenge(request, principal);
    }

    @GetMapping
    public List<ChallengeResponse> getPublicChallenges(
            @AuthenticationPrincipal UserPrincipal principal) {

        return challengeService.getPublicChallenges(principal);
    }

    @PostMapping("/{challengeId}/join")
    @ResponseStatus(HttpStatus.CREATED)
    public void joinChallenge(
            @PathVariable UUID challengeId,
            @AuthenticationPrincipal UserPrincipal principal) {

        logger.info("User {} is trying to join a Challenge.", principal.userId());
        challengeService.joinChallenge(challengeId, principal);
    }

    @GetMapping("/{challengeId}/participants")
    public List<ParticipantResponse> getParticipants(
            @PathVariable UUID challengeId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        return challengeService.getParticipants(
                challengeId,
                principal,
                authorizationHeader
        );
    }
}
