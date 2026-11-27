package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, UUID> {

    List<Challenge> findAllByTenantIdAndVisibilityAndStatusOrderByCreatedAtDesc(
            UUID tenantId,
            String visibility,
            String status
    );

    Optional<Challenge> findByChallengeIdAndTenantId(
            UUID challengeId,
            UUID tenantId
    );
}
