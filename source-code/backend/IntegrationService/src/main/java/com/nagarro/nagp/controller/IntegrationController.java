package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ConnectIntegrationRequest;
import com.nagarro.nagp.dto.IntegrationResponse;
import com.nagarro.nagp.service.IntegrationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations")
public class IntegrationController {

    private static final Logger logger = LoggerFactory.getLogger(IntegrationController.class);

    private final IntegrationService integrationService;

    public IntegrationController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @PostMapping("/connect")
    @ResponseStatus(HttpStatus.CREATED)
    public IntegrationResponse connect(
            @Valid @RequestBody ConnectIntegrationRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return integrationService.connect(request, principal);
    }

    @GetMapping
    public List<IntegrationResponse> getMyIntegrations(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return integrationService.getMyIntegrations(principal);
    }

    @DeleteMapping("/{integrationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disconnect(
            @PathVariable UUID integrationId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        logger.info("Starting disconnection of an Integration {}", integrationId);
        integrationService.disconnect(integrationId, principal);
    }
}
