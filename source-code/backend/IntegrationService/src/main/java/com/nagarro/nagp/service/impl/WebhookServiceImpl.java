package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.dto.ActivityServiceRequest;
import com.nagarro.nagp.dto.ExternalActivityEventRequest;
import com.nagarro.nagp.dto.WebhookResponse;
import com.nagarro.nagp.entity.Integration;
import com.nagarro.nagp.entity.IntegrationEvent;
import com.nagarro.nagp.repository.IntegrationEventRepository;
import com.nagarro.nagp.repository.IntegrationRepository;
import com.nagarro.nagp.service.EventPublisher;
import com.nagarro.nagp.service.WebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class WebhookServiceImpl implements WebhookService {

    private final IntegrationRepository integrationRepository;
    private final IntegrationEventRepository eventRepository;
    private final EventPublisher eventPublisher;

    public WebhookServiceImpl(
            IntegrationRepository integrationRepository,
            IntegrationEventRepository eventRepository,
            EventPublisher eventPublisher
    ) {
        this.integrationRepository = integrationRepository;
        this.eventRepository = eventRepository;
        this.eventPublisher = eventPublisher;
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

        Map<String, Object> eventDetail = new LinkedHashMap<>();

        eventDetail.put("integrationEventId", savedEvent.getEventId().toString());
        eventDetail.put("externalEventId", request.externalEventId());
        eventDetail.put("provider", normalizedProvider);
        eventDetail.put("tenantId", integration.getTenantId().toString());
        eventDetail.put("userId", integration.getUserId().toString());
        eventDetail.put("habitId", request.habitId().toString());
        eventDetail.put("actualValue", request.actualValue());
        eventDetail.put("activityDate", request.activityDate().toString());

        try {
            eventPublisher.publishIntegrationEvent(eventDetail);
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Integration event could not be published",
                    exception
            );
        }

        return new WebhookResponse(
                savedEvent.getEventId(),
                normalizedProvider,
                savedEvent.getExternalEventId(),
                "RECEIVED",
                "Integration event accepted for asynchronous processing"
        );
    }
}
