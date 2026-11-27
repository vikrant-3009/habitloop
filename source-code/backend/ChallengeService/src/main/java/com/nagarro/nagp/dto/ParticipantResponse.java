package com.nagarro.nagp.dto;

import java.time.Instant;
import java.util.UUID;

public record ParticipantResponse(
        UUID participantId,
        UUID userId,
        String fullName,
        Instant joinedAt,
        String status
) {
}
