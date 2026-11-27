package com.nagarro.nagp.client;

import com.nagarro.nagp.dto.MemberLookupRequest;
import com.nagarro.nagp.dto.MemberNameResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.user-service.base-url}") String userServiceBaseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(userServiceBaseUrl)
                .build();
    }

    public List<MemberNameResponse> getMemberNames(
            List<UUID> userIds,
            String authorizationHeader) {

        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }

        try {
            List<MemberNameResponse> response = restClient.post()
                    .uri("/api/users/members/lookup")
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .body(new MemberLookupRequest(userIds))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return response != null ? response : List.of();

        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve participant names from User Service",
                    exception
            );
        }
    }
}
