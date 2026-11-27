package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.client.UserServiceClient;
import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ChallengeResponse;
import com.nagarro.nagp.dto.CreateChallengeRequest;
import com.nagarro.nagp.dto.MemberNameResponse;
import com.nagarro.nagp.dto.ParticipantResponse;
import com.nagarro.nagp.entity.Challenge;
import com.nagarro.nagp.entity.ChallengeParticipant;
import com.nagarro.nagp.repository.ChallengeParticipantRepository;
import com.nagarro.nagp.repository.ChallengeRepository;
import com.nagarro.nagp.service.ChallengeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChallengeServiceImpl implements ChallengeService {

    private static final Logger logger = LoggerFactory.getLogger(ChallengeServiceImpl.class);

    private final ChallengeRepository challengeRepository;
    private final ChallengeParticipantRepository participantRepository;
    private final UserServiceClient userServiceClient;

    public ChallengeServiceImpl(
            ChallengeRepository challengeRepository,
            ChallengeParticipantRepository participantRepository,
            UserServiceClient userServiceClient) {
        this.challengeRepository = challengeRepository;
        this.participantRepository = participantRepository;
        this.userServiceClient = userServiceClient;
    }

    @Override
    @Transactional
    public ChallengeResponse createChallenge(
            CreateChallengeRequest request,
            UserPrincipal principal) {

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "Challenge end date cannot be before start date"
            );
        }

        Challenge challenge = Challenge.builder()
                .tenantId(principal.tenantId())
                .name(request.name().trim())
                .description(request.description())
                .target(request.target())
                .unit(request.unit().trim())
                .visibility(request.visibility())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .createdBy(principal.userId())
                .status("ACTIVE")
                .build();

        Challenge savedChallenge = challengeRepository.save(challenge);

        ChallengeParticipant participant = ChallengeParticipant.builder()
                .challengeId(savedChallenge.getChallengeId())
                .tenantId(principal.tenantId())
                .userId(principal.userId())
                .status("JOINED")
                .build();

        participantRepository.save(participant);

        return toResponse(savedChallenge);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChallengeResponse> getPublicChallenges(UserPrincipal principal) {

        return challengeRepository
                .findAllByTenantIdAndVisibilityAndStatusOrderByCreatedAtDesc(
                        principal.tenantId(),
                        "PUBLIC",
                        "ACTIVE"
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void joinChallenge(UUID challengeId, UserPrincipal principal) {

        logger.info("In Challenge Service: JoinChallenge");

        Challenge challenge = challengeRepository
                .findByChallengeIdAndTenantId(
                        challengeId,
                        principal.tenantId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Challenge not found"
                ));

        logger.info("Challenge is found");

        if (!"PUBLIC".equals(challenge.getVisibility())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot join a private challenge without an invitation"
            );
        }

        logger.info("Challenge is Public");

        if (!"ACTIVE".equals(challenge.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This challenge is not active"
            );
        }

        logger.info("Challenge is active");

        if (challenge.getEndDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This challenge has already ended"
            );
        }

        logger.info("Challenge is not ended");

        if (participantRepository.existsByChallengeIdAndUserId(
                challengeId,
                principal.userId())) {

            logger.warn("User {} has already joined challenge {}",
                    principal.userId(), challengeId);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already joined this challenge"
            );
        }

        logger.info("Saving the participant details for joining the challenge.");

        ChallengeParticipant participant = ChallengeParticipant.builder()
                .challengeId(challengeId)
                .tenantId(principal.tenantId())
                .userId(principal.userId())
                .status("JOINED")
                .build();

        participantRepository.save(participant);
    }

    @Override
    public List<ParticipantResponse> getParticipants(
            UUID challengeId,
            UserPrincipal principal,
            String authorizationHeader) {

        Challenge challenge = challengeRepository
                .findByChallengeIdAndTenantId(
                        challengeId,
                        principal.tenantId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Challenge not found"
                ));

        if (!"PUBLIC".equals(challenge.getVisibility())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Participant details are not available for private challenges"
            );
        }

        List<ChallengeParticipant> participants =
                participantRepository
                        .findAllByChallengeIdAndTenantIdAndStatusOrderByJoinedAtAsc(
                                challengeId,
                                principal.tenantId(),
                                "JOINED"
                        );

        if (participants.isEmpty()) {
            return List.of();
        }

        List<UUID> userIds = participants.stream()
                .map(ChallengeParticipant::getUserId)
                .distinct()
                .toList();

        List<MemberNameResponse> memberNames =
                userServiceClient.getMemberNames(userIds, authorizationHeader);

        Map<UUID, String> fullNamesByUserId = memberNames.stream()
                .collect(Collectors.toMap(
                        MemberNameResponse::userId,
                        MemberNameResponse::fullName,
                        (first, second) -> first
                ));

        return participants.stream()
                .map(participant -> new ParticipantResponse(
                        participant.getParticipantId(),
                        participant.getUserId(),
                        fullNamesByUserId.getOrDefault(
                                participant.getUserId(),
                                "Participant"
                        ),
                        participant.getJoinedAt(),
                        participant.getStatus()
                ))
                .toList();
    }

    private ChallengeResponse toResponse(Challenge challenge) {
        return new ChallengeResponse(
                challenge.getChallengeId(),
                challenge.getName(),
                challenge.getDescription(),
                challenge.getTarget(),
                challenge.getUnit(),
                challenge.getVisibility(),
                challenge.getStartDate(),
                challenge.getEndDate(),
                challenge.getCreatedBy(),
                challenge.getStatus(),
                challenge.getCreatedAt()
        );
    }
}
