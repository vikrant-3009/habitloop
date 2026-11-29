package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.service.EventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequest;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequestEntry;
import software.amazon.awssdk.services.eventbridge.model.PutEventsResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class EventPublisherImpl implements EventPublisher {

    private final EventBridgeClient eventBridgeClient;
    private final ObjectMapper objectMapper;
    private final String eventBusName;

    public EventPublisherImpl(
            EventBridgeClient eventBridgeClient,
            ObjectMapper objectMapper,
            @Value("${app.aws.event-bus-name}") String eventBusName
    ) {
        this.eventBridgeClient = eventBridgeClient;
        this.objectMapper = objectMapper;
        this.eventBusName = eventBusName;
    }

    public void publishIntegrationEvent(Map<String, Object> detail) {

        try {
            String detailJson = objectMapper.writeValueAsString(detail);

            PutEventsRequestEntry entry = PutEventsRequestEntry.builder()
                    .eventBusName(eventBusName)
                    .source("habitloop.integration")
                    .detailType("IntegrationEventReceived")
                    .detail(detailJson)
                    .build();

            PutEventsResponse response = eventBridgeClient.putEvents(
                    PutEventsRequest.builder()
                            .entries(entry)
                            .build()
            );

            if (response.failedEntryCount() != null
                    && response.failedEntryCount() > 0) {

                String error = response.entries().getFirst().errorMessage();
                throw new IllegalStateException(
                        "EventBridge rejected the integration event: " + error
                );
            }

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not serialize integration event",
                    exception
            );
        }
    }
}
