package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ChallengeResponse;
import com.nagarro.nagp.dto.CreateChallengeRequest;
import com.nagarro.nagp.dto.ParticipantResponse;

import java.util.List;
import java.util.UUID;

public interface ChallengeService {

    ChallengeResponse createChallenge(
            CreateChallengeRequest request,
            UserPrincipal principal);

    List<ChallengeResponse> getPublicChallenges(UserPrincipal principal);

    void joinChallenge(UUID challengeId, UserPrincipal principal);

    List<ParticipantResponse> getParticipants(
            UUID challengeId,
            UserPrincipal principal,
            String authorizationHeader);
}
