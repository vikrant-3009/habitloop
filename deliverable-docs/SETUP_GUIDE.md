# HabitLoop – Local Setup Guide

## 1. Overview

This guide explains how to set up and run the HabitLoop application locally using Docker Compose.

Docker Compose starts the following components:

- SvelteKit frontend
- StencilJS UI component library (built as part of the frontend Docker image)
- Six Spring Boot microservices
- PostgreSQL database

The application can be accessed through the frontend, which communicates with the backend services through its server-side API proxy.

## 2. Prerequisites

Install the following tools before proceeding:

| Tool | Purpose |
|---|---|
| Git | Clone the project repository |
| Docker Desktop | Run containers locally |
| Docker Compose | Orchestrate the application containers |

Docker Desktop includes Docker Compose. Ensure Docker Desktop is running before executing the commands.

You do not need to install Java, Maven, Node.js, or PostgreSQL separately because the application dependencies and database run through Docker.

## 3. Clone the Repository

Clone the HabitLoop repository:

```bash
git clone <repository-url>
```

Navigate to the project root:

```bash
cd <repository-folder>
```

The relevant project structure is:

```text
workspace/
├── source-code/
│   ├── backend/
│   │   ├── UserService/
│   │   ├── ActivityService/
│   │   ├── ChallengeService/
│   │   ├── IntegrationService/
│   │   ├── AnalyticsService/
│   │   └── RecommendationService/
│   └── frontend/
│       ├── habitloop-web/
│       └── habitloop-ui/
├── infrastructure/
│   └── docker/
│       ├── docker-compose.yml
│       └── .env
└── README.md
```

## 4. Configure Environment Variables

Navigate to:

```text
infrastructure/docker/
```

Create a `.env` file in this directory if it is not already present.

Configure the following variables:

```env
JWT_SECRET=<base64-encoded-secret>
INTERNAL_SERVICE_TOKEN=<strong-random-token>
WEBHOOK_SECRET=<strong-random-webhook-secret>
```

### Configuration details

| Variable | Description |
|---|---|
| `JWT_SECRET` | Shared secret used by the User Service to generate JWT tokens and by the other services to validate them |
| `INTERNAL_SERVICE_TOKEN` | Shared token used for authentication between internal service endpoints |
| `WEBHOOK_SECRET` | Secret used to authenticate incoming integration webhook requests |

**Important:**
- Use the same `JWT_SECRET` across all six backend services.
- Use the same `INTERNAL_SERVICE_TOKEN` wherever internal service communication requires it.
- Keep the `.env` file private and do not commit it to Git.
- Use strong, randomly generated values instead of the example placeholders.

## 5. Build and Start the Application

Open a terminal at the project root.

Run:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  up --build -d
```

This command:

1. Builds the Docker images for the frontend and backend services.
2. Creates the PostgreSQL container.
3. Starts the six backend microservices.
4. Starts the SvelteKit frontend.
5. Creates a persistent Docker volume for PostgreSQL data.
6. Runs the containers in detached mode.

The first build may take some time because Maven dependencies, Node packages, and Docker base images need to be downloaded.

## 6. Verify Running Containers

Check the status of all containers:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  ps
```

Verify that the PostgreSQL database, six backend services, and frontend are running.

If a container is not running successfully, inspect its logs.

Example to check logs of activity service:
```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  logs -f activity-service
```

## 7. Access the Application

Once the containers are running, open the following URL:

**Frontend:**

```text
http://localhost:3000
```

The frontend communicates with the backend services through the SvelteKit server-side API proxy.

### Backend service ports

| Service | Local Port |
|---|---:|
| User Service | 9081 |
| Activity Service | 9082 |
| Challenge Service | 9083 |
| Integration Service | 9084 |
| Analytics Service | 9085 |
| Recommendation Service | 9086 |

These services are also available on their respective local ports for API testing.

## 8. Verify Application Functionality

After opening the frontend, perform the following checks:

1. **Registration:** Register a new organization and its first owner account.
2. **Login:** Log in using the registered account.
3. **Habit Management:** Create a habit and log an activity.
4. **Challenges:** Create a challenge, browse available challenges, and join one.
5. **Integrations:** Connect the simulated Fitbit integration.
6. **Analytics:** View activity summaries and dashboard trends.
7. **Recommendations:** Generate and view habit recommendations.

These checks validate the main application workflows across the frontend and backend services.

## 9. View Application Logs

To view logs for all containers:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  logs -f
```

To inspect a particular service, for example the User Service:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  logs -f user-service
```

Replace `user-service` with the relevant Compose service name when inspecting another component.

Press `Ctrl + C` to stop following the logs. This does not stop the containers.

## 10. Stop the Application

To stop all running containers:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  down
```

This stops and removes the containers and Compose-created network.

**Database persistence:** The named PostgreSQL volume is retained, so database data remains available when the application is started again.

To start the application again:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  up -d
```

## 11. Reset the Local Database (Optional)

If you need to remove the existing local database data and start with a fresh database, run:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  down -v
```

**Warning:** The `-v` option removes the Compose-managed PostgreSQL volume. All locally stored application data will be permanently deleted.

Use this command only when a complete database reset is required.

## 12. Troubleshooting

| Issue | Suggested action |
|---|---|
| Docker daemon is unavailable | Start Docker Desktop and retry |
| Container exits during startup | Inspect the container logs |
| Frontend cannot communicate with a backend | Verify the backend containers are running and the service URLs use Docker service names |
| Database connection failure | Check PostgreSQL startup logs and database configuration |
| Authentication or JWT validation failure | Verify that all backend services use the same `JWT_SECRET` |
| Internal service request returns 401 | Verify that the caller and receiving service use the same `INTERNAL_SERVICE_TOKEN` |
| Port already in use | Stop the process using the port or change the relevant port mapping |
| Changes are not reflected in the container | Rebuild the relevant image using `docker compose up --build -d` |

## 13. Important Notes

- Docker Compose is used for local development and testing.
- PostgreSQL data is persisted using a named Docker volume.
- Each microservice maintains its own database schema and database credentials.
- The frontend uses a server-side proxy to communicate with backend services.
- The Fitbit integration is simulated for demonstration purposes; it does not implement a real Fitbit OAuth connection.
- AWS services such as ECS, RDS, DynamoDB, EventBridge, and Lambda are part of the cloud deployment architecture and are not started by the local Docker Compose setup.

---

**Local application URL:** `http://localhost:3000`

**Deployment environment:** Docker Compose (Local)