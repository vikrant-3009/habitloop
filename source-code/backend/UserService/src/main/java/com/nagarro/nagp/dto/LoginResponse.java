package com.nagarro.nagp.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        UUID tenantId,
        String fullName,
        String email,
        String role
) {
}
