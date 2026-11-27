package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.ChallengeParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChallengeParticipantRepository extends JpaRepository<ChallengeParticipant, UUID> {

    /**
     *
     * @param challengeId
     * @param userId
     * @return True if the User has already joined the challenge, False otherwise.
     */
    boolean existsByChallengeIdAndUserId(UUID challengeId, UUID userId);

    /**
     *
     * @param challengeId
     * @param tenantId
     * @param status
     * @return participants for a challenge
     */
    List<ChallengeParticipant>
    findAllByChallengeIdAndTenantIdAndStatusOrderByJoinedAtAsc(
            UUID challengeId,
            UUID tenantId,
            String status
    );
}
