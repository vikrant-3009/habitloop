CREATE TABLE activity_service.habits (
    habit_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    frequency VARCHAR(30) NOT NULL,
    target INTEGER NOT NULL,
    unit VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_habits_tenant_user
ON activity_service.habits(tenant_id, user_id);


CREATE TABLE activity_service.activity_logs (
    log_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    habit_id UUID NOT NULL,
    actual_value INTEGER NOT NULL,
    activity_date DATE NOT NULL,
    source VARCHAR(30) NOT NULL DEFAULT 'MANUAL',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_activity_logs_habit
        FOREIGN KEY (habit_id)
        REFERENCES activity_service.habits(habit_id)
);

CREATE INDEX idx_activity_logs_tenant_user
ON activity_service.activity_logs(tenant_id, user_id);