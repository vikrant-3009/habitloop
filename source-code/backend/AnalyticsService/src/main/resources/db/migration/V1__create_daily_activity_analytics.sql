CREATE TABLE analytics_service.daily_activity_analytics (
    analytics_id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    user_id UUID NOT NULL,
    habit_id UUID NOT NULL,
    activity_date DATE NOT NULL,
    total_value INTEGER NOT NULL DEFAULT 0,
    activity_count INTEGER NOT NULL DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_daily_user_habit
        UNIQUE (tenant_id, user_id, habit_id, activity_date),

    CONSTRAINT chk_total_value
        CHECK (total_value >= 0),

    CONSTRAINT chk_activity_count
        CHECK (activity_count >= 0)
);

CREATE INDEX idx_daily_analytics_tenant_user_date
ON analytics_service.daily_activity_analytics
    (tenant_id, user_id, activity_date);
