CREATE TABLE challenge_service.challenges (
    challenge_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    target INTEGER NOT NULL,
    unit VARCHAR(50) NOT NULL,
    visibility VARCHAR(20) NOT NULL DEFAULT 'PUBLIC',
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_by UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_challenge_dates
        CHECK (end_date >= start_date),

    CONSTRAINT chk_challenge_target
        CHECK (target > 0),

    CONSTRAINT chk_challenge_visibility
        CHECK (visibility IN ('PUBLIC', 'PRIVATE'))
);

CREATE INDEX idx_challenges_tenant
ON challenge_service.challenges(tenant_id);

CREATE INDEX idx_challenges_visibility
ON challenge_service.challenges(tenant_id, visibility, status);


CREATE TABLE challenge_service.challenge_participants (
    participant_id UUID PRIMARY KEY,
    challenge_id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'JOINED',

    CONSTRAINT fk_participant_challenge
        FOREIGN KEY (challenge_id)
        REFERENCES challenge_service.challenges(challenge_id),

    CONSTRAINT uk_challenge_participant
        UNIQUE (challenge_id, user_id)
);

CREATE INDEX idx_participants_tenant_user
ON challenge_service.challenge_participants(tenant_id, user_id);