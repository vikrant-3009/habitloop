package com.nagarro.nagp.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ChallengeResponse(
        UUID challengeId,
        String name,
        String description,
        Integer target,
        String unit,
        String visibility,
        LocalDate startDate,
        LocalDate endDate,
        UUID createdBy,
        String status,
        Instant createdAt
) {
}
