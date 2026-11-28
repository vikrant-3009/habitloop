package com.nagarro.nagp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient activityServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.analytics-service.base-url:http://localhost:9085}") String analyticsBaseUrl
    ) {
        return builder
                .baseUrl(analyticsBaseUrl)
                .build();
    }
}
