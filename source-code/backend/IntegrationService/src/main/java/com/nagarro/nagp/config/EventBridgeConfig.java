package com.nagarro.nagp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;

@Configuration
public class EventBridgeConfig {

    @Bean
    public EventBridgeClient eventBridgeClient(
            @Value("${app.aws.region}") String region
    ) {
        return EventBridgeClient.builder()
                .region(Region.of(region))
                .build();
    }
}
