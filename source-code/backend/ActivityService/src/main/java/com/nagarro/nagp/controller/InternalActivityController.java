package com.nagarro.nagp.controller;

import com.nagarro.nagp.dto.ActivityLogResponse;
import com.nagarro.nagp.dto.ExternalActivityLogRequest;
import com.nagarro.nagp.service.ActivityLogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/internal/activity-logs")
public class InternalActivityController {

    private final ActivityLogService activityLogService;
    private final String serviceToken;

    public InternalActivityController(
            ActivityLogService activityLogService,
            @Value("${app.internal.service-token}") String serviceToken
    ) {
        this.activityLogService = activityLogService;
        this.serviceToken = serviceToken;
    }

    @PostMapping
    public ResponseEntity<ActivityLogResponse> createExternalActivityLog(
            @RequestHeader("X-Internal-Service-Token") String suppliedToken,
            @Valid @RequestBody ExternalActivityLogRequest request
    ) {
        boolean validToken = MessageDigest.isEqual(
                serviceToken.getBytes(StandardCharsets.UTF_8),
                suppliedToken.getBytes(StandardCharsets.UTF_8)
        );

        if (!validToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ActivityLogResponse response =
                activityLogService.logExternalActivity(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
