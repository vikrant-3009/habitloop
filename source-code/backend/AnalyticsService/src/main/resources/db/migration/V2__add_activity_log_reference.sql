ALTER TABLE analytics_service.daily_activity_analytics
ADD COLUMN last_activity_log_id UUID;

CREATE TABLE analytics_service.processed_activity_events (
    activity_log_id UUID PRIMARY KEY,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
