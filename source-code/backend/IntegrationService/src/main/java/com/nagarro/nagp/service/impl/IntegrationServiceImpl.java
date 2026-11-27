package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.controller.IntegrationController;
import com.nagarro.nagp.dto.ConnectIntegrationRequest;
import com.nagarro.nagp.dto.IntegrationResponse;
import com.nagarro.nagp.entity.Integration;
import com.nagarro.nagp.repository.IntegrationRepository;
import com.nagarro.nagp.service.IntegrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class IntegrationServiceImpl implements IntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(IntegrationServiceImpl.class);

    private final IntegrationRepository integrationRepository;

    public IntegrationServiceImpl(IntegrationRepository integrationRepository) {
        this.integrationRepository = integrationRepository;
    }

    @Override
    @Transactional
    public IntegrationResponse connect(
            ConnectIntegrationRequest request,
            UserPrincipal principal
    ) {

        String provider = request.provider()
                .trim()
                .toUpperCase(Locale.ROOT);

        Optional<Integration> existingIntegration =
                integrationRepository.findByTenantIdAndUserIdAndProvider(
                        principal.tenantId(),
                        principal.userId(),
                        provider
                );

        if (existingIntegration.isPresent()) {
            Integration integration = existingIntegration.get();

            if ("CONNECTED".equals(integration.getStatus())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This provider is already connected"
                );
            }

            // Reconnect the existing integration
            integration.setStatus("CONNECTED");
            integration.setExternalAccountId(request.externalAccountId());

            return toResponse(integration);
        }

        // First-time connection
        Integration integration = Integration.builder()
                .tenantId(principal.tenantId())
                .userId(principal.userId())
                .provider(provider)
                .externalAccountId(request.externalAccountId())
                .status("CONNECTED")
                .build();

        return toResponse(integrationRepository.save(integration));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IntegrationResponse> getMyIntegrations(UserPrincipal principal) {
        return integrationRepository
                .findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
                        principal.tenantId(),
                        principal.userId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void disconnect(UUID integrationId, UserPrincipal principal) {
        logger.info("In Integration Service: Disconnect Integration");

        Integration integration = integrationRepository
                .findByIntegrationIdAndTenantIdAndUserId(
                        integrationId,
                        principal.tenantId(),
                        principal.userId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Integration not found"
                ));

        if ("DISCONNECTED".equals(integration.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Integration is already disconnected"
            );
        }

        integration.setStatus("DISCONNECTED");

        logger.info("In Integration Service: Integration Disconnected");
    }

    private IntegrationResponse toResponse(Integration integration) {
        return new IntegrationResponse(
                integration.getIntegrationId(),
                integration.getProvider(),
                integration.getStatus(),
                integration.getExternalAccountId(),
                integration.getCreatedAt(),
                integration.getUpdatedAt()
        );
    }
}
