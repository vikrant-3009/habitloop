package com.nagarro.nagp.repository;

import com.nagarro.nagp.entity.IntegrationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IntegrationEventRepository extends JpaRepository<IntegrationEvent, UUID> {

    boolean existsByProviderAndExternalEventId(
            String provider,
            String externalEventId
    );
}
