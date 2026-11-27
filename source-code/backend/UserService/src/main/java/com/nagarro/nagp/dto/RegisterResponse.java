package com.nagarro.nagp.dto;

import java.util.UUID;

public record RegisterResponse(
        UUID tenantId,
        String organizationName,
        UUID userId,
        String fullName,
        String email,
        String role,
        String message
) {
}
