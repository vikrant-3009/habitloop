CREATE TABLE recommendation_service.recommendations (
    recommendation_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    habit_id UUID,
    type VARCHAR(30) NOT NULL,
    message VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_recommendation_status
        CHECK (status IN ('ACTIVE', 'DISMISSED'))
);

CREATE INDEX idx_recommendations_tenant_user
ON recommendation_service.recommendations(tenant_id, user_id, status);