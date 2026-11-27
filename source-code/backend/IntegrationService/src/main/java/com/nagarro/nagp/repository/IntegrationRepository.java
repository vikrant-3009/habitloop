package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.Integration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IntegrationRepository extends JpaRepository<Integration, UUID> {

    List<Integration> findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
            UUID tenantId,
            UUID userId
    );

    Optional<Integration> findByIntegrationIdAndTenantIdAndUserId(
            UUID integrationId,
            UUID tenantId,
            UUID userId
    );

    boolean existsByTenantIdAndUserIdAndProviderAndStatus(
            UUID tenantId,
            UUID userId,
            String provider,
            String status
    );

    Optional<Integration> findByTenantIdAndUserIdAndProvider(
            UUID tenantId,
            UUID userId,
            String provider
    );

    Optional<Integration> findByProviderAndExternalAccountIdAndStatus(
            String provider,
            String externalAccountId,
            String status
    );
}
