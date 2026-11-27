package com.nagarro.nagp.dto;

import java.util.UUID;

public record MemberNameResponse(
        UUID userId,
        String fullName
) {
}
