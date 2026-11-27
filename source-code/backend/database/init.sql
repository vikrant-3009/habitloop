
-- User Service
CREATE ROLE user_service_user
LOGIN PASSWORD 'user_service_dev';

CREATE SCHEMA user_service
AUTHORIZATION user_service_user;


-- Activity Service
CREATE ROLE activity_service_user
LOGIN PASSWORD 'activity_service_dev';

CREATE SCHEMA activity_service
AUTHORIZATION activity_service_user;


-- Challenge Service
CREATE ROLE challenge_service_user
LOGIN PASSWORD 'challenge_service_dev';

CREATE SCHEMA challenge_service
AUTHORIZATION challenge_service_user;


-- Integration Service
CREATE ROLE integration_service_user
LOGIN PASSWORD 'integration_service_dev';

CREATE SCHEMA integration_service
AUTHORIZATION integration_service_user;


-- Analytics Service
CREATE ROLE analytics_service_user
LOGIN PASSWORD 'analytics_service_dev';

CREATE SCHEMA analytics_service
AUTHORIZATION analytics_service_user;


-- Recommendation Service
CREATE ROLE recommendation_service_user
LOGIN PASSWORD 'recommendation_service_dev';

CREATE SCHEMA recommendation_service
AUTHORIZATION recommendation_service_user;


-- Grant database connection access
GRANT CONNECT ON DATABASE habitloop TO
    user_service_user,
    activity_service_user,
    challenge_service_user,
    integration_service_user,
    analytics_service_user,
    recommendation_service_user;
