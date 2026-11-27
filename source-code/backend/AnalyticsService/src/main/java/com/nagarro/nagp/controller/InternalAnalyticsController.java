package com.nagarro.nagp.controller;

import com.nagarro.nagp.dto.ActivityEventRequest;
import com.nagarro.nagp.dto.AnalyticsEventResponse;
import com.nagarro.nagp.jwt.JwtAuthenticationFilter;
import com.nagarro.nagp.service.AnalyticsEventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/internal/analytics")
public class InternalAnalyticsController {

    private static final Logger logger = LoggerFactory.getLogger(InternalAnalyticsController.class);

    private final AnalyticsEventService analyticsEventService;
    private final String serviceToken;

    public InternalAnalyticsController(
            AnalyticsEventService analyticsEventService,
            @Value("${app.internal.service-token}") String serviceToken
    ) {
        this.analyticsEventService = analyticsEventService;
        this.serviceToken = serviceToken;
    }

    @PostMapping("/activities")
    public ResponseEntity<AnalyticsEventResponse> processActivity(
            @RequestHeader("X-Internal-Service-Token") String suppliedToken,
            @Valid @RequestBody ActivityEventRequest request
    ) {
        logger.info("In InternalAnalyticsController: processActivity");

        boolean validToken = MessageDigest.isEqual(
                serviceToken.getBytes(StandardCharsets.UTF_8),
                suppliedToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        logger.info("Token is valid");

        AnalyticsEventResponse response =
                analyticsEventService.processActivityEvent(request);

        return ResponseEntity.ok(response);
    }
}
