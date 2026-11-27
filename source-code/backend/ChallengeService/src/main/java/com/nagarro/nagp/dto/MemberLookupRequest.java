package com.nagarro.nagp.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record MemberLookupRequest(
        List<@NotNull UUID> userIds
) {
}
