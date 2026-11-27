CREATE TABLE integration_service.integrations (
    integration_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    provider VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONNECTED',
    external_account_id VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_user_provider
        UNIQUE (tenant_id, user_id, provider),

    CONSTRAINT chk_integration_status
        CHECK (status IN ('CONNECTED', 'DISCONNECTED'))
);

CREATE INDEX idx_integrations_tenant_user
ON integration_service.integrations(tenant_id, user_id);


CREATE TABLE integration_service.integration_events (
    event_id UUID PRIMARY KEY,
    integration_id UUID NOT NULL,
    provider VARCHAR(50) NOT NULL,
    external_event_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    activity_name VARCHAR(150),
    actual_value INTEGER,
    activity_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_event_integration
        FOREIGN KEY (integration_id)
        REFERENCES integration_service.integrations(integration_id),

    CONSTRAINT uk_provider_external_event
        UNIQUE (provider, external_event_id),

    CONSTRAINT chk_event_status
        CHECK (status IN ('RECEIVED', 'PROCESSED', 'FAILED'))
);

CREATE INDEX idx_integration_events_integration
ON integration_service.integration_events(integration_id);