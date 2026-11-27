package com.nagarro.nagp.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record MemberLookupRequest(
        @NotEmpty(message = "User IDs are required")
        @Size(max = 100, message = "A maximum of 100 user IDs is allowed")
        List<@NotNull UUID> userIds
) {
}
