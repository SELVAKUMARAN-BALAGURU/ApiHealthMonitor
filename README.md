# API Sentinel

**API Sentinel** is a full-stack API health monitoring and incident-management platform. It registers API endpoints, probes them at configurable intervals, calculates uptime and latency metrics, creates incidents after repeated failures, supports team investigation workflows, sends notifications, and streams updates to the UI.

- **Live demo:** https://api-health-monitor-ten.vercel.app
- **Repository:** https://github.com/SELVAKUMARAN-BALAGURU/ApiHealthMonitor

## Overview

API Sentinel combines automated monitoring with incident operations:

- Register and manage HTTP API monitors
- Run scheduled or on-demand health checks
- Detect operational, degraded, and down states
- Calculate uptime, average latency, response status, and failure trends
- Create incidents after three consecutive failures
- Resolve incidents automatically after recovery
- Assign developers, add comments, and maintain audit timelines
- Receive email and real-time WebSocket notifications
- Generate AI-assisted root-cause analysis with Ollama or Google Gemini
- Isolate data by organization using multi-tenant backend boundaries

## Architecture

```text
React + Vite Frontend
        |
        | REST / WebSocket (JWT Bearer authentication)
        v
Spring Boot Backend
  Controllers -> Services -> Repositories -> JPA
        |
        +--> H2 (development)
        +--> PostgreSQL (production)
        +--> Mail server (email alerts)
        +--> Ollama / Gemini (AI analysis)
        +--> Monitored HTTP endpoints
```

The backend follows a layered architecture:

```text
controller -> service -> repository -> entity/database
              |
              +-> security, scheduler, websocket, exception, DTO
```

## Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.3.5, Spring Security, JWT, Spring Data JPA, Spring WebFlux, WebSocket/STOMP |
| Database | H2 for development, PostgreSQL 16 for production/Docker |
| Frontend | React 18, Vite 5, React Router, Axios, Tailwind CSS, Recharts, Lucide React |
| Real-time | SockJS and STOMP |
| Notifications | Spring Mail and MailHog |
| AI | Ollama or Google Gemini |
| API documentation | SpringDoc OpenAPI / Swagger UI |
| Containerization | Docker and Docker Compose |

## Project Structure

```text
ApiHealthMonitor/
├── backend/
│   ├── src/main/java/com/apisentinel/
│   │   ├── controller/       # REST endpoints
│   │   ├── service/          # Business and monitoring logic
│   │   ├── repository/       # JPA persistence
│   │   ├── entity/           # Domain entities and enums
│   │   ├── dto/              # API request and response models
│   │   ├── security/         # JWT, authentication, SSRF protection
│   │   ├── scheduler/        # Scheduled health-check execution
│   │   ├── websocket/        # Real-time update broadcasting
│   │   ├── config/           # Application configuration
│   │   └── exception/        # Centralized error handling
│   └── src/test/java/        # Backend tests
├── frontend/
│   └── src/
│       ├── pages/            # Application screens
│       ├── components/       # Reusable UI components
│       ├── context/          # Authentication and WebSocket state
│       └── api/              # Axios API client
├── docker-compose.yml        # PostgreSQL and MailHog services
└── ARCHITECTURE.md           # Detailed architecture documentation
```

## Features

### API Monitoring

- Configurable HTTP method, endpoint, interval, timeout, and expected status
- Optional authentication and request headers
- Optional expected-response keyword
- SLA latency threshold
- Pause and resume monitors
- Manual on-demand checks
- Paginated monitoring history
- Uptime, average latency, and failed-check analytics

### Status Classification

| Status | Description |
|---|---|
| `OPERATIONAL` | Endpoint responds with the expected status and within the SLA threshold |
| `DEGRADED` | Endpoint responds successfully but exceeds its latency threshold |
| `DOWN` | Endpoint is unreachable or returns an unexpected status/error |
| `PAUSED` | Scheduled monitoring is disabled for the monitor |

### Incident Management

- Automatic incident creation after the configured consecutive-failure threshold
- Severity levels such as low, medium, high, and critical
- Incident acknowledgement and investigation states
- Developer assignment
- Investigation comments
- Resolution notes and recovery handling
- Immutable event timeline
- AI-assisted root-cause analysis

### Dashboard and UI

- Summary cards for monitor and incident status
- Performance and response-time charts
- Monitor filtering and search
- Incident filtering and search
- Settings and notification preferences
- Live updates through WebSockets

## Local Development

### Prerequisites

- Java 21+
- Maven 3.9+ or the included Maven wrapper command
- Node.js 18+
- npm
- Docker and Docker Compose, optional for PostgreSQL and MailHog

### 1. Start PostgreSQL and MailHog

From the repository root:

```bash
docker compose up -d
```

Available services:

| Service | Address |
|---|---|
| PostgreSQL | `localhost:5432` |
| MailHog SMTP | `localhost:1025` |
| MailHog UI | http://localhost:8025 |

PostgreSQL credentials used by the compose configuration:

- Database: `health_monitor`
- Username: `postgres`
- Password: `postgres`

### 2. Start the Backend

The default development profile uses the in-memory H2 database and does not require PostgreSQL.

```bash
cd backend
./mvnw spring-boot:run
```

On Windows:

```cmd
cd backend
mvnw.cmd spring-boot:run
```

Backend endpoints:

- API base: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs
- H2 console: http://localhost:8080/h2-console

H2 settings:

- JDBC URL: `jdbc:h2:mem:apisentinel;DB_CLOSE_DELAY=-1`
- Username: `sa`
- Password: empty

To use PostgreSQL:

```bash
cd backend
SPRING_PROFILES_ACTIVE=postgres ./mvnw spring-boot:run
```

On Windows:

```cmd
cd backend
set SPRING_PROFILES_ACTIVE=postgres
mvnw.cmd spring-boot:run
```

### 3. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend normally runs at http://localhost:3000 or on the port selected by Vite.

Set `VITE_API_BASE_URL` when the backend is hosted outside the frontend origin.

```env
VITE_API_BASE_URL=http://localhost:8080
```

Restart Vite after changing environment variables.

## Demo Credentials

The backend initializes demo users and organizations.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@apisentinel.com` | `admin123` |
| Developer | `developer@apisentinel.com` | `dev123` |

## Backend Configuration

Key environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | `8080` | Backend HTTP port |
| `SPRING_PROFILES_ACTIVE` | `dev` | Use `dev` or `postgres` |
| `APP_JWT_SECRET` | Development secret | JWT signing secret; override in production |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/health_monitor` | PostgreSQL URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | PostgreSQL password |
| `AI_ENABLED` | `true` | Enable AI analysis |
| `AI_PROVIDER` | `ollama` | `ollama` or `gemini` |
| `OLLAMA_URL` | `http://localhost:11434` | Ollama API base URL |
| `OLLAMA_MODEL` | `llama3:8b` | Ollama model |
| `GEMINI_API_KEY` | Empty | Google Gemini API key |
| `GEMINI_MODEL` | `gemini-4-hydrogen` | Gemini model identifier |

Always replace the default JWT secret in deployed environments.

## REST API Overview

Authentication:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

Monitors:

- `GET /api/dashboard` and dashboard analytics
- `GET /api/monitors`
- `GET /api/monitors/{id}`
- `POST /api/monitors`
- `PUT /api/monitors/{id}`
- `DELETE /api/monitors/{id}`
- `PATCH /api/monitors/{id}/pause`
- `PATCH /api/monitors/{id}/resume`
- `POST /api/monitors/{id}/test`
- `GET /api/monitors/{id}/history`
- `GET /api/monitors/{id}/analytics`

Incidents:

- `GET /api/incidents`
- `GET /api/incidents/{id}`
- `POST /api/incidents/{id}/acknowledge`
- `POST /api/incidents/{id}/investigate`
- `POST /api/incidents/{id}/resolve`
- `PATCH /api/incidents/{id}/assign`
- `GET /api/incidents/{id}/comments`
- `POST /api/incidents/{id}/comments`
- `GET /api/incidents/{id}/timeline`
- `GET /api/incidents/developers`
- `GET /api/incidents/{id}/ai-analysis`
- `POST /api/incidents/{id}/ai-analysis`

Use the Swagger UI for complete request and response schemas.

## Real-Time Channels

The backend exposes WebSocket/STOMP integration for live updates:

- `/topic/monitor-updates`
- `/topic/incident-updates`
- `/topic/notifications`
- SockJS endpoint: `/ws-endpoint`

## Testing

Run backend tests:

```bash
cd backend
./mvnw test
```

On Windows:

```cmd
cd backend
mvnw.cmd test
```

The test suite includes coverage for incident behavior, monitoring engine behavior, authentication, and security-related logic.

Build the frontend:

```bash
cd frontend
npm run build
```

## Docker

The backend Docker image uses a Maven build stage and an Eclipse Temurin 21 runtime stage.

```bash
cd backend
docker build -t api-sentinel-backend .
docker run --rm -p 8080:8080 api-sentinel-backend
```

The root Compose file currently provisions PostgreSQL and MailHog. Run it with:

```bash
docker compose up -d
```

## Deployment Notes

- Set a strong `APP_JWT_SECRET`.
- Enable PostgreSQL with `SPRING_PROFILES_ACTIVE=postgres`.
- Configure both the frontend origin and backend CORS/URL settings for cross-origin deployment.
- Use HTTPS in production.
- Configure a production SMTP provider or keep MailHog only for local testing.
- Configure `GEMINI_API_KEY` or point `OLLAMA_URL` at an accessible Ollama instance.
- Do not expose the H2 console or development credentials in production.
- Review SSRF protection settings before enabling public monitor registration.

## License

No license has been specified in this repository. All rights remain with the repository owner unless a license is added.

## Contributing

1. Fork the repository.
2. Create a feature branch.
3. Implement and test your changes.
4. Open a pull request describing the change and test coverage.
