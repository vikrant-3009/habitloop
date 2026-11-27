package com.nagarro.nagp.dto;

import java.time.Instant;
import java.util.UUID;

public record MemberResponse(
        UUID userId,
        UUID tenantId,
        String fullName,
        String email,
        String role,
        String status,
        Instant createdAt
) {
}
