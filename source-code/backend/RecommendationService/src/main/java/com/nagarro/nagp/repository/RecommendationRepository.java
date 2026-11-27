package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, UUID> {

    List<Recommendation> findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
            UUID tenantId,
            UUID userId
    );

    List<Recommendation> findAllByTenantIdAndUserIdAndStatusOrderByCreatedAtDesc(
            UUID tenantId,
            UUID userId,
            String status
    );

    Optional<Recommendation> findByRecommendationIdAndTenantIdAndUserId(
            UUID recommendationId,
            UUID tenantId,
            UUID userId
    );
}
