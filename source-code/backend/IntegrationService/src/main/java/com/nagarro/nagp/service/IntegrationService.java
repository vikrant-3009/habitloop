package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.ConnectIntegrationRequest;
import com.nagarro.nagp.dto.IntegrationResponse;

import java.util.List;
import java.util.UUID;

public interface IntegrationService {

    IntegrationResponse connect(
            ConnectIntegrationRequest request,
            UserPrincipal principal
    );

    List<IntegrationResponse> getMyIntegrations(
            UserPrincipal principal
    );

    void disconnect(
            UUID integrationId,
            UserPrincipal principal
    );
}
