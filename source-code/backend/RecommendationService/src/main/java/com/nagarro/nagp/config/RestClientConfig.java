package com.nagarro.nagp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient activityServiceRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl("http://localhost:9085")
                .build();
    }
}
