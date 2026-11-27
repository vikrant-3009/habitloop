package com.nagarro.nagp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ConnectIntegrationRequest(
        @NotBlank
        @Pattern(regexp = "FITBIT", message = "Supported provider is FITBIT")
        String provider,

        @NotBlank(message = "External account ID is required")
        @Size(max = 255, message = "External account ID cannot exceed 255 characters")
        String externalAccountId
) {
}
