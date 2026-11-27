package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.dto.ActivityServiceRequest;
import com.nagarro.nagp.dto.ExternalActivityEventRequest;
import com.nagarro.nagp.dto.WebhookResponse;
import com.nagarro.nagp.entity.Integration;
import com.nagarro.nagp.entity.IntegrationEvent;
import com.nagarro.nagp.repository.IntegrationEventRepository;
import com.nagarro.nagp.repository.IntegrationRepository;
import com.nagarro.nagp.service.WebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class WebhookServiceImpl implements WebhookService {

    private final IntegrationRepository integrationRepository;
    private final IntegrationEventRepository eventRepository;
    private final RestClient activityServiceRestClient;
    private final String activityServiceUrl;
    private final String internalServiceToken;

    public WebhookServiceImpl(
            IntegrationRepository integrationRepository,
            IntegrationEventRepository eventRepository,
            RestClient activityServiceRestClient,
            @Value("${app.activity-service.base-url}") String activityServiceUrl,
            @Value("${app.internal.service-token}") String internalServiceToken
    ) {
        this.integrationRepository = integrationRepository;
        this.eventRepository = eventRepository;
        this.activityServiceRestClient = activityServiceRestClient;
        this.activityServiceUrl = activityServiceUrl;
        this.internalServiceToken = internalServiceToken;
    }

    @Override
    @Transactional
    public WebhookResponse receiveEvent(
            String provider,
            ExternalActivityEventRequest request
    ) {
        String normalizedProvider = provider.trim().toUpperCase(Locale.ROOT);

        if (!"FITBIT".equals(normalizedProvider)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported provider"
            );
        }
        boolean duplicate = eventRepository
                .existsByProviderAndExternalEventId(
                        normalizedProvider,
                        request.externalEventId()
                );

        if (duplicate) {
            return new WebhookResponse(
                    null,
                    normalizedProvider,
                    request.externalEventId(),
                    "DUPLICATE",
                    "Event has already been received"
            );
        }

        Integration integration = integrationRepository
                .findByProviderAndExternalAccountIdAndStatus(
                        normalizedProvider,
                        request.externalAccountId(),
                        "CONNECTED"
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No connected integration found for this account"
                ));

        IntegrationEvent event = IntegrationEvent.builder()
                .integrationId(integration.getIntegrationId())
                .provider(normalizedProvider)
                .externalEventId(request.externalEventId())
                .eventType(request.eventType())
                .activityName(request.activityName())
                .actualValue(request.actualValue())
                .activityDate(request.activityDate())
                .status("RECEIVED")
                .build();

        IntegrationEvent savedEvent = eventRepository.save(event);

        try {
            ActivityServiceRequest activityRequest =
                    new ActivityServiceRequest(
                            integration.getTenantId(),
                            integration.getUserId(),
                            request.habitId(),
                            request.actualValue(),
                            request.activityDate()
                    );

            activityServiceRestClient.post()
                    .uri(activityServiceUrl + "/internal/activity-logs")
                    .header(
                            "X-Internal-Service-Token",
                            internalServiceToken
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(activityRequest)
                    .retrieve()
                    .toBodilessEntity();

            savedEvent.setStatus("PROCESSED");

            return new WebhookResponse(
                    savedEvent.getEventId(),
                    normalizedProvider,
                    savedEvent.getExternalEventId(),
                    "PROCESSED",
                    "External activity successfully recorded"
            );
        } catch (Exception exception) {
            savedEvent.setStatus("FAILED");

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Activity Service could not process the external event",
                    exception
            );
        }
    }
}
