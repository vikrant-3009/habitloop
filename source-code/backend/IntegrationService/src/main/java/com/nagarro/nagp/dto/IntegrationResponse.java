package com.nagarro.nagp.dto;

import java.time.Instant;
import java.util.UUID;

public record IntegrationResponse(
        UUID integrationId,
        String provider,
        String status,
        String externalAccountId,
        Instant createdAt,
        Instant updatedAt
) {
}
