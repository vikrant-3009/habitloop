# HabitLoop – Architecture Overview

## Repository Link
> [vikrant-3009/habitloop](https://github.com/vikrant-3009/habitloop)

## 1. Project Overview

HabitLoop is a multi-tenant activity tracking platform designed to help users build consistent habits, participate in community challenges, connect external integrations, and monitor their progress through analytics and recommendations.

The application follows a **microservices architecture**, where each business capability is implemented as an independent Spring Boot service. The frontend communicates with these services through a SvelteKit-based API proxy.

The system is designed with the following objectives:

- Multi-tenant architecture with logical data isolation.
- Independent and loosely coupled microservices.
- Secure authentication and authorization using JWT.
- Reusable frontend components.
- Support for external activity integrations.
- Asynchronous event processing.
- Scalable analytics and recommendation capabilities.
- AWS-based containerized deployment.

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Frontend Framework | SvelteKit |
| UI Component Library | StencilJS |
| Backend Framework | Java 21, Spring Boot 4 |
| API Communication | REST APIs |
| Authentication | JWT, Spring Security |
| Transactional Database | Amazon RDS PostgreSQL |
| Analytics Storage | Amazon DynamoDB |
| Event Bus | Amazon EventBridge |
| Event Processing | AWS Lambda |
| Containerization | Docker |
| Container Registry | Amazon ECR |
| Container Orchestration | Amazon ECS on EC2 |
| Load Balancing | Application Load Balancer |
| Secrets Management | AWS Secrets Manager |
| Monitoring and Logging | Amazon CloudWatch |
| Cloud Region | AWS ap-south-1 (Mumbai) |

## 3. High-Level System Architecture

HabitLoop consists of a frontend application, six independent backend microservices, and supporting AWS infrastructure.

### Architecture Diagram

```mermaid
flowchart TB
    USER["User / Browser"]

    subgraph FRONTEND["Frontend Layer"]
        WEB["SvelteKit Web Application"]
        UI["StencilJS Component Library"]
        WEB --- UI
    end

    USER --> WEB

    subgraph BACKEND["Backend Microservices"]
        US["User Service"]
        AS["Activity Service"]
        CS["Challenge Service"]
        IS["Integration Service"]
        ANS["Analytics Service"]
        RS["Recommendation Service"]
    end

    WEB --> US
    WEB --> AS
    WEB --> CS
    WEB --> IS
    WEB --> ANS
    WEB --> RS

    subgraph DATA["Data Layer"]
        RDS[("Amazon RDS PostgreSQL")]
        DDB[("Amazon DynamoDB")]
    end

    US --> RDS
    AS --> RDS
    CS --> RDS
    IS --> RDS
    ANS --> RDS
    RS --> RDS

    subgraph EVENTS["Event-Driven Processing"]
        EB["Amazon EventBridge"]
        L1["Integration Processor Lambda"]
        L2["Analytics Processor Lambda"]
    end

    IS -.-> EB
    EB --> L1
    L1 -.-> AS
    AS -.-> EB
    EB --> L2
    L2 --> DDB
    ANS -.-> DDB
```

*Note: Dashed connections represent asynchronous integrations or connections that are planned to be implemented.*

### Application Request Flow

1. Users access the application through the browser.
2. The SvelteKit frontend handles user interactions and communicates with backend APIs.
3. The SvelteKit server-side API proxy forwards requests to the appropriate microservice.
4. Backend services validate JWT tokens and enforce tenant-aware access.
5. Services interact with their respective PostgreSQL schemas for transactional operations.
6. Event-driven operations use EventBridge and Lambda for asynchronous processing.

## 4. Microservices Architecture

HabitLoop consists of six independent microservices.

### 4.1 User Service

**Responsibility:** Authentication, user management, and tenant management.

Key functionalities:

- Organization registration.
- User registration and login.
- JWT token generation.
- Tenant and user management.
- Owner and member role management.
- Retrieving organization members for other services.

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register an organization and owner |
| POST | `/api/auth/login` | Authenticate user |
| POST | `/api/users/members` | Add organization member |
| GET | `/api/users/members` | Retrieve organization members |
| POST | `/api/users/members/lookup` | Retrieve selected member details |

**Database:** PostgreSQL – `user_service` schema.

### 4.2 Activity Service

**Responsibility:** Habit management and activity tracking.

Key functionalities:

- Create and retrieve habits.
- Record manual activity logs.
- Retrieve activity history.
- Process activity logs received from internal integrations.
- Publish activity events for downstream analytics processing.

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/activities/habits` | Create a habit |
| GET | `/api/activities/habits` | Retrieve user habits |
| POST | `/api/activities/habits/{habitId}/logs` | Record activity |
| GET | `/api/activities/habits/{habitId}/logs` | Retrieve habit activity logs |
| POST | `/internal/activity-logs` | Record externally received activity |

**Database:** PostgreSQL – `activity_service` schema.

### 4.3 Challenge Service

**Responsibility:** Community challenges and participant management.

Key functionalities:

- Create challenges.
- Retrieve available public challenges.
- Join challenges.
- Retrieve challenge participants.
- Automatically add the challenge creator as a participant.
- Retrieve participant names through the User Service.

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/challenges` | Create a challenge |
| GET | `/api/challenges` | Retrieve available challenges |
| POST | `/api/challenges/{challengeId}/join` | Join a challenge |
| GET | `/api/challenges/{challengeId}/participants` | Retrieve participants |

**Database:** PostgreSQL – `challenge_service` schema.

### 4.4 Integration Service

**Responsibility:** External activity provider integration and webhook processing.

Key functionalities:

- Connect external providers.
- Disconnect integrations.
- Retrieve connected integrations.
- Receive external activity webhook events.
- Validate provider and connected account.
- Detect duplicate external events.
- Publish integration events to EventBridge.

For the current implementation, Fitbit connectivity is simulated. Real Fitbit OAuth and live provider API synchronization are not implemented.

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/integrations/connect` | Connect an integration |
| GET | `/api/integrations` | Retrieve integrations |
| DELETE | `/api/integrations/{integrationId}` | Disconnect integration |
| POST | `/api/integrations/webhooks/{provider}` | Receive external webhook |

**Database:** PostgreSQL – `integration_service` schema.

### 4.5 Analytics Service

**Responsibility:** Activity aggregation and progress analysis.

Key functionalities:

- Retrieve activity summaries.
- Calculate total activity value and activity count.
- Calculate current activity streaks.
- Generate daily activity trends.
- Calculate habit-level progress.
- Provide dashboard analytics.

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/analytics/dashboard` | Retrieve analytics dashboard |
| POST | `/internal/analytics/activities` | Internal activity analytics ingestion |

**Database:** PostgreSQL – `analytics_service` schema.

Amazon DynamoDB is additionally introduced for event-driven analytics aggregates. Its integration with the Analytics Service read path is a planned extension.

### 4.6 Recommendation Service

**Responsibility:** Generate personalized, rule-based habit recommendations.

Key functionalities:

- Analyze recent activity over a seven-day period.
- Generate recommendations based on activity consistency.
- Retrieve active recommendations.
- Dismiss recommendations.

Current recommendation rules:

| Condition | Recommendation |
|---|---|
| No activity recorded | GET_STARTED |
| Activity on fewer than 3 days | CONSISTENCY |
| Activity on 3 or more days | MAINTAIN_PROGRESS |

Important APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/recommendations/generate` | Generate recommendations |
| GET | `/api/recommendations` | Retrieve recommendations |
| PATCH | `/api/recommendations/{id}/dismiss` | Dismiss a recommendation |

**Database:** PostgreSQL – `recommendation_service` schema.

## 5. Microservice Communication

The application uses synchronous REST communication for operations that require immediate responses and asynchronous event communication for decoupled processing.

### 5.1 Synchronous Communication

The following interactions use REST APIs:

| Source | Target | Purpose |
|---|---|---|
| Frontend | User Service | Registration, login and member management |
| Frontend | Activity Service | Habit and activity management |
| Frontend | Challenge Service | Challenge operations |
| Frontend | Integration Service | Integration management |
| Frontend | Analytics Service | Dashboard information |
| Frontend | Recommendation Service | Recommendation operations |
| Challenge Service | User Service | Retrieve participant details |

Internal service-to-service calls use authentication headers and JWT forwarding where applicable.

### 5.2 Asynchronous Communication

Amazon EventBridge acts as the central event bus.

The architecture uses two event types:

| Event Source | Event Type | Consumer |
|---|---|---|
| Integration Service | `IntegrationEventReceived` | Integration Processor Lambda |
| Activity Service | `ActivityLogged` | Analytics Processor Lambda |

**Integration Event Flow**

```mermaid
flowchart TD
    A["External Provider Webhook"]
    B["Integration Service"]
    C["Save Integration Event in RDS"]
    D["Amazon EventBridge"]
    E["Integration Processor Lambda"]
    F["Activity Service"]
    G["Save External Activity Log"]

    A --> B --> C --> D --> E --> F --> G
```

The Integration Processor Lambda validates the incoming event and calls the Activity Service internal API to record the activity.

**Analytics Event Flow**

```mermaid
flowchart TD
    A["Activity Service"]
    B["Publish ActivityLogged Event"]
    C["Amazon EventBridge"]
    D["Analytics Processor Lambda"]
    E["Validate Event"]
    F["DynamoDB Transaction"]
    G["Update Daily Aggregate"]
    H["Store Idempotency Marker"]

    A --> B --> C --> D --> E --> F
    F --> G
    F --> H
```

The Analytics Processor Lambda updates DynamoDB using a transactional write. The transaction stores an event-processing marker and updates the corresponding daily aggregate, ensuring that duplicate event IDs do not increment the aggregate repeatedly.

**Event payload fields:**

- `activityLogId`
- `tenantId`
- `userId`
- `habitId`
- `actualValue`
- `activityDate`

## 6. Database Design

HabitLoop uses different database technologies based on the nature of the data and access patterns.

### 6.1 Amazon RDS PostgreSQL

PostgreSQL is the primary transactional database.

Each microservice maintains its own schema and database credentials.

| Microservice | Database Schema |
|---|---|
| User Service | `user_service` |
| Activity Service | `activity_service` |
| Challenge Service | `challenge_service` |
| Integration Service | `integration_service` |
| Analytics Service | `analytics_service` |
| Recommendation Service | `recommendation_service` |

This provides logical separation of service-owned data while using a shared RDS PostgreSQL instance.

### 6.2 Amazon DynamoDB

DynamoDB is used for event-driven analytics aggregates.

Table name: `nagp-habitloop-analytics`

Primary key structure:

| Key | Format |
|---|---|
| Partition Key (PK) | `TENANT#tenantId#USER#userId` |
| Sort Key (SK) | `DATE#YYYY-MM-DD#HABIT#habitId` |

An additional item is stored for idempotency:

| Key | Format |
|---|---|
| PK | `EVENT#activityLogId` |
| SK | `PROCESSED` |

The aggregate item maintains:

- `totalActivityValue`
- `activityCount`

The table uses on-demand capacity mode.

## 7. Multi-Tenancy and Security

HabitLoop follows a tenant-aware application design.

Security mechanisms include:

- JWT-based authentication.
- BCrypt password hashing.
- Tenant ID and user ID claims in JWT tokens.
- Role-based authorization.
- Separate database credentials for each microservice.
- Independent PostgreSQL schemas.
- Internal service authentication using a shared service token.
- Webhook authentication using a configured secret.
- AWS IAM roles for ECS tasks and Lambda functions.
- AWS Secrets Manager for sensitive credentials.
- Security groups restricting application and database connectivity.
- Private database subnets with no public database access.

The application derives tenant identity from the authenticated principal rather than trusting tenant identifiers supplied by frontend requests.

## 8. AWS Deployment Architecture

The application is deployed in AWS Mumbai (`ap-south-1`).

| AWS Service | Usage |
|---|---|
| Amazon VPC | Network isolation |
| Public Subnets | Internet-facing load balancer and controlled infrastructure access |
| Application Subnets | Application workloads |
| Database Subnets | RDS PostgreSQL |
| Internet Gateway | Public internet connectivity |
| Application Load Balancer | Frontend traffic distribution |
| Amazon ECS on EC2 | Container orchestration |
| Amazon ECR | Docker image storage |
| Amazon RDS PostgreSQL | Transactional database |
| Amazon DynamoDB | Analytics aggregates |
| Amazon EventBridge | Event routing |
| AWS Lambda | Asynchronous event processing |
| AWS Secrets Manager | Secret storage |
| Amazon CloudWatch | Logs and monitoring |

### Deployment Flow

1. Build Docker images for the frontend and six backend services.
2. Push the images to Amazon ECR.
3. Create ECS task definitions using the respective ECR images.
4. Deploy the application containers to the ECS cluster.
5. Configure the Application Load Balancer to route traffic to the frontend.
6. Configure RDS connectivity and service credentials.
7. Configure EventBridge subscribers and Lambda functions.
8. Configure IAM roles and security groups for service communication.
9. Monitor application logs using CloudWatch.

## 9. Design Decisions

The following design decisions were made during implementation:

| Decision | Reason |
|---|---|
| Microservices architecture | Independent business capabilities and service ownership |
| SvelteKit frontend | Modern frontend framework with server-side API proxy |
| StencilJS component library | Reusable UI components |
| PostgreSQL | Relational transactional data |
| DynamoDB | Event-driven aggregate storage |
| EventBridge | Decoupled asynchronous event routing |
| Lambda | Serverless event processing |
| ECS on EC2 | Container orchestration with control over compute capacity |
| Separate schemas and credentials | Logical database separation |
| Secrets Manager | Centralized secret storage |

## 10. Assumptions and Current Limitations

- The application is deployed in a single AWS region.
- The current ECS deployment uses a single EC2 container instance and does not provide high availability.
- RDS uses a single-AZ deployment.
- Fitbit connectivity is simulated; real OAuth integration and live wearable synchronization are not implemented.
- Recommendation generation is rule-based rather than AI/ML-driven.
- PostgreSQL remains the primary transactional database.
- DynamoDB is used for event-driven aggregate storage.
- The Analytics Service's DynamoDB read integration is not yet completed.
- Automatic Activity Service event publishing and the complete integration event-processing workflow require final end-to-end verification.
- NAT Gateway deployment was avoided to reduce infrastructure cost.
- Application availability, scaling and recovery capabilities can be enhanced in a production deployment.

## 11. Conclusion

HabitLoop demonstrates a multi-tenant microservices-based application combining modern frontend technologies, Spring Boot backend services, relational and NoSQL databases, and AWS cloud infrastructure.

The architecture separates business responsibilities across independent services while using REST APIs for synchronous interactions and EventBridge with Lambda for asynchronous processing.

The design provides a foundation for extending the platform with additional external integrations, advanced analytics, recommendation capabilities, and more scalable deployment configurations.