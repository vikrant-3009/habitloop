package com.nagarro.nagp.controller;

import com.nagarro.nagp.dto.ExternalActivityEventRequest;
import com.nagarro.nagp.dto.WebhookResponse;
import com.nagarro.nagp.service.WebhookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/integrations/webhooks")
public class WebhookController {

    private final WebhookService webhookService;
    private final String webhookSecret;

    public WebhookController(
            WebhookService webhookService,
            @Value("${app.webhook.secret}") String webhookSecret
    ) {
        this.webhookService = webhookService;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/{provider}")
    public ResponseEntity<WebhookResponse> receiveWebhook(
            @PathVariable String provider,
            @RequestHeader("X-Webhook-Secret") String suppliedSecret,
            @Valid @RequestBody ExternalActivityEventRequest request
    ) {
        boolean validSecret = MessageDigest.isEqual(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                suppliedSecret.getBytes(StandardCharsets.UTF_8)
        );

        if (!validSecret) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        WebhookResponse response = webhookService.receiveEvent(provider, request);

        return ResponseEntity.ok(response);
    }
}
