package com.nagarro.nagp.dto;

import java.util.UUID;

public record WebhookResponse(
        UUID eventId,
        String provider,
        String externalEventId,
        String status,
        String message
) {
}
