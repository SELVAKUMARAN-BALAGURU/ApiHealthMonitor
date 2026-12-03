# API Health Monitoring and Incident Management Platform
## System Architecture & Component Specification

---

### 1. Project Overview
**API Health Monitoring and Incident Management Platform** is a full-stack web application designed to continuously monitor the availability and performance of APIs. It periodically sends HTTP requests to registered API endpoints, measures response time, checks HTTP status codes, and detects failures or unusual delays. When an API becomes unavailable, the system automatically generates incidents, notifies responsible developers, and tracks the resolution process. It also provides real-time dashboards, uptime statistics, performance analytics, and historical reports.

#### Technology Stack:
* **Backend**: Java, Spring Boot, Spring Security, WebSocket (STOMP), REST APIs
* **Frontend**: React.js (Vite, TailwindCSS, Recharts)
* **Database**: PostgreSQL (with HikariCP)
* **Concurrency & Async**: Java 21 Virtual Threads / Spring WebClient, Spring Events
* **Notifications**: SMTP Email, Slack Webhooks, Discord/Custom Webhooks

---

### 2. High-Level Architectural Diagram

```mermaid
flowchart TD
    subgraph ClientLayer["Frontend Layer (React.js SPA)"]
        UI["React Dashboard & UI\n(Vite + TailwindCSS + Recharts)"]
        WS_Client["STOMP / WebSocket Client\n(Live Status Updates & Alerts)"]
        HTTP_Client["Axios / React Query\n(REST API Calls)"]
    end

    subgraph SecurityLayer["Security & Gateway Layer"]
        CORS["CORS & Rate Limiter"]
        AuthFilter["Spring Security Filter Chain\n(JWT Authentication & RBAC)"]
    end

    subgraph BackendLayer["Backend Application Layer (Spring Boot)"]
        subgraph Controllers["API & Socket Controllers"]
            REST_Ctrl["REST Controllers\n(/api/endpoints, /api/incidents, /api/metrics)"]
            WS_Broker["WebSocket Message Broker\n(STOMP over SockJS - /topic/status, /topic/incidents)"]
        end

        subgraph CoreServices["Business Logic Services"]
            EndpointMgr["Endpoint Management Service"]
            SchedulerEngine["Dynamic Polling Scheduler\n(Virtual Threads / TaskScheduler)"]
            ProbeWorker["HTTP Probe Worker\n(WebClient / HttpClient)"]
            AnomalyEngine["Failure Detection & Anomaly Engine"]
            IncidentService["Incident Lifecycle Manager"]
            AlertService["Notification Dispatcher\n(Async Event Listener)"]
            AnalyticsService["Metrics & Aggregation Service"]
        end
    end

    subgraph StorageLayer["Data & Persistence Layer"]
        Postgres[(PostgreSQL Database\nEndpoints, Logs, Incidents, Users)]
        HikariPool["HikariCP Connection Pool"]
    end

    subgraph ExternalTargets["External Monitored APIs & Alert Channels"]
        TargetAPIs["External APIs\n(GET / POST / PUT endpoints)"]
        Slack["Slack Webhook"]
        Email["SMTP / Email Service"]
        CustomWebhook["Discord / Custom Webhook"]
    end

    %% Client to Backend
    UI --> HTTP_Client & WS_Client
    HTTP_Client --> CORS --> AuthFilter --> REST_Ctrl
    WS_Client <--> WS_Broker

    %% Controller to Services
    REST_Ctrl --> EndpointMgr & IncidentService & AnalyticsService
    AnalyticsService --> REST_Ctrl

    %% Scheduler & Probe flow
    SchedulerEngine --> ProbeWorker
    ProbeWorker -->|HTTP/HTTPS Probes| TargetAPIs
    TargetAPIs -.->|Response / Timeout| ProbeWorker
    ProbeWorker --> AnomalyEngine

    %% Anomaly to Incident & Alerts
    AnomalyEngine -->|Save Check Result| AnalyticsService
    AnomalyEngine -->|Threshold Exceeded| IncidentService
    IncidentService --> AlertService
    AlertService --> Slack & Email & CustomWebhook

    %% Real-time pushing
    AnomalyEngine -->|Push Health Ping| WS_Broker
    IncidentService -->|Push Incident Event| WS_Broker

    %% Persistence
    AnalyticsService --> HikariPool --> Postgres
    IncidentService --> HikariPool --> Postgres
    EndpointMgr --> HikariPool --> Postgres
```

---

### 3. Detailed Component Breakdown

#### 1. Frontend Layer (React.js SPA)
* **Real-time Status Dashboard**: Displays global health status badges (`Operational`, `Degraded`, `Major Outage`), response time trends, and uptime SLA percentages.
* **WebSocket Integration**: Connects via STOMP/SockJS to `/ws-endpoint`. Listens to `/topic/metrics` and `/topic/incidents` to update latency charts and incident banners instantly without manual page refreshes.
* **Incident Management Workspace**: Allows on-call engineers to view active incidents, acknowledge ownership, update status (`Investigating`, `Identified`, `Resolved`), and post timeline notes.
* **Endpoint Configuration Studio**: UI to add/edit monitored APIs, define expected HTTP status codes, response time thresholds (SLAs), polling intervals (e.g., 30s, 1m, 5m), request headers, and authentication tokens.

#### 2. Security & Access Control (Spring Security + JWT)
* **Stateless Authentication**: Issues signed JWTs upon login. All protected REST endpoints authenticate via a custom `OncePerRequestFilter`.
* **Role-Based Access Control (RBAC)**:
  * `ADMIN`: Add/modify monitored endpoints, configure alert webhooks, manage users.
  * `DEVELOPER / ON-CALL`: Acknowledge and resolve incidents, view logs, trigger manual health checks.
  * `VIEWER / STAKEHOLDER`: Read-only access to public uptime pages and analytics.

#### 3. Monitoring & Polling Engine (Spring Boot + Java 21)
* **Dynamic Scheduler (`ThreadPoolTaskScheduler` or Virtual Threads)**:
  * Reads active endpoints from PostgreSQL.
  * Uses Java 21 virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`) or non-blocking Spring `WebClient` so thousands of concurrent API requests do not block system threads.
* **Probe Execution**:
  * Executes the HTTP request (custom method, headers, request body).
  * Measures DNS resolution time, time-to-first-byte (TTFB), total latency, and HTTP status code.
  * Asserts against defined criteria: status code matching, response payload regex/JSON assertions, and latency timeouts.
* **Metric Logging**: Saves every ping result (status code, latency ms, timestamp, success flag) to the database.

#### 4. Incident & Anomaly Detection Engine
* **Consecutive Failure Threshold**: To prevent false alarms from temporary network blips, an incident is triggered only after $N$ consecutive failures (e.g., 3 failed checks).
* **Degraded Performance Detection**: Detects latency spikes exceeding the configured SLA threshold (e.g., average latency > 2000ms over 5 checks).
* **Incident Lifecycle State Machine**:
  ```
  [TRIGGERED] ──> [INVESTIGATING] ──> [IDENTIFIED] ──> [MONITORING] ──> [RESOLVED]
  ```
* **Auto-Recovery**: If a failing API recovers and passes consecutive health checks, the engine automatically flags the incident as resolved and timestamps the resolution.

#### 5. Notification & Alerting Dispatcher
* **Asynchronous Event-Driven Alerts**: Uses Spring's `@Async` and `@EventListener` (or internal queue) to ensure alert dispatching never slows down the monitoring loop.
* **Notification Channels**:
  * **Email**: HTML alert emails via Spring Mail (`JavaMailSender`).
  * **Slack / Discord**: Formatted rich cards sent via webhook payloads.
  * **Custom Webhook**: JSON payloads pushed to third-party endpoints.
* **Alert Throttling & Deduplication**: Prevents alert storms by grouping repeated failures and honoring mute rules during ongoing incidents.

#### 6. Real-Time WebSocket Broker (STOMP)
* Pushes probe status updates directly to connected browser clients using lightweight STOMP topics:
  * `/topic/endpoint/{id}`: Live latency stream.
  * `/topic/incidents`: Real-time creation, update, and closure of incidents.
  * `/topic/system-status`: Overall platform health status.

#### 7. Analytics & Aggregation Engine
* Calculates standard availability metrics:
  $$\text{Uptime Percentage} = \left(\frac{\text{Successful Checks}}{\text{Total Checks}}\right) \times 100$$
  $$\text{MTTR (Mean Time to Resolve)} = \frac{\sum (\text{Incident Resolved Time} - \text{Incident Triggered Time})}{\text{Total Incidents}}$$
* **Aggregated Rollups**: Runs scheduled nightly rollups (hourly/daily averages) to keep raw health check query times fast.

---

### 4. End-to-End Incident Lifecycle Flow

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Developer / On-Call
    participant Sch as Scheduler & Worker
    participant Target as External Target API
    participant Anomaly as Anomaly Detection
    participant DB as PostgreSQL
    participant Inc as Incident Service
    participant Alert as Notification Service
    participant WS as WebSocket Broker
    participant UI as React Frontend

    loop Scheduled Interval (e.g., Every 30s)
        Sch->>Target: HTTP Request (GET/POST)
        alt API Fails or Times out
            Target--xSch: Connection Timeout / 500 Internal Error
            Sch->>DB: Log Failed Check (Status, Latency)
            Sch->>Anomaly: Evaluate Failure Counter
            Anomaly->>Anomaly: Consecutive failures == Threshold (e.g., 3)
            Anomaly->>Inc: Trigger New Incident
            Inc->>DB: Create Incident (Status: OPEN, Severity: HIGH)
            par Broadcast & Notify
                Inc->>WS: Broadcast new incident event
                WS-->>UI: Live Alert Banner & Sound in React UI
            and Alert Channels
                Inc->>Alert: Send Alert Event
                Alert-->>Dev: Slack Notification & Email Alert
            end
        else API Responds Normally
            Target-->>Sch: 200 OK (120ms)
            Sch->>DB: Log Successful Check
            Sch->>WS: Push Live Metric Ping
            WS-->>UI: Update Latency Graph in Real-Time
        end
    end

    Note over Dev, UI: Developer investigates and resolves issue
    Dev->>UI: Acknowledge & Update Incident to RESOLVED
    UI->>Inc: POST /api/incidents/{id}/resolve
    Inc->>DB: Update Incident (Status: RESOLVED, ResolvedAt: Now)
    Inc->>WS: Broadcast Incident Resolved
    WS-->>UI: Update Dashboard Status to "Operational"
```

---

### 5. Database Schema Design (PostgreSQL)

```mermaid
erDiagram
    USERS ||--o{ INCIDENTS : manages
    USERS ||--o{ MONITORED_ENDPOINTS : creates
    MONITORED_ENDPOINTS ||--o{ HEALTH_CHECK_LOGS : produces
    MONITORED_ENDPOINTS ||--o{ INCIDENTS : triggers
    MONITORED_ENDPOINTS ||--o{ ALERT_CONFIGS : has
    INCIDENTS ||--o{ INCIDENT_TIMELINE : contains

    USERS {
        uuid id PK
        string email
        string password_hash
        string full_name
        string role "ADMIN, DEVELOPER, VIEWER"
        timestamp created_at
    }

    MONITORED_ENDPOINTS {
        uuid id PK
        uuid created_by FK
        string name "e.g. Auth Service"
        string url "https://api.example.com/health"
        string http_method "GET, POST, HEAD"
        jsonb headers
        text request_body
        int expected_status_code "200"
        int check_interval_seconds "30"
        int timeout_ms "5000"
        boolean is_active
        timestamp created_at
    }

    HEALTH_CHECK_LOGS {
        bigserial id PK
        uuid endpoint_id FK
        int status_code
        int response_time_ms
        boolean is_successful
        text error_message
        timestamp checked_at "Indexed for time-series queries"
    }

    INCIDENTS {
        uuid id PK
        uuid endpoint_id FK
        uuid assigned_to FK
        string title
        string status "OPEN, INVESTIGATING, RESOLVED"
        string severity "CRITICAL, WARNING, INFO"
        timestamp started_at
        timestamp resolved_at
    }

    INCIDENT_TIMELINE {
        uuid id PK
        uuid incident_id FK
        uuid user_id FK
        string message
        string status_change
        timestamp created_at
    }

    ALERT_CONFIGS {
        uuid id PK
        uuid endpoint_id FK
        string channel_type "SLACK, EMAIL, WEBHOOK"
        string destination "Webhook URL or Email address"
        int consecutive_failure_threshold "3"
        boolean is_enabled
    }
```

---

### 6. Recommended Project Directory Structure

```text
Api_Health_Monitor/
├── backend/                               # Spring Boot Application
│   ├── src/main/java/com/healthmonitor/
│   │   ├── config/                        # SecurityConfig, WebSocketConfig, AsyncConfig
│   │   ├── controller/                    # EndpointController, IncidentController, MetricsController
│   │   ├── engine/                        # Core Polling Engine
│   │   │   ├── DynamicTaskScheduler.java  # Schedules monitoring jobs
│   │   │   ├── HttpProbeWorker.java       # Executes HTTP requests
│   │   │   └── AnomalyDetector.java       # Evaluates failures & SLAs
│   │   ├── model/                         # JPA Entities (Endpoint, Incident, HealthCheckLog, User)
│   │   ├── repository/                    # Spring Data JPA Repositories
│   │   ├── service/                       # Business Logic (IncidentService, NotificationService)
│   │   └── websocket/                     # STOMP Handlers & DTOs
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/                  # Flyway / Liquibase SQL migration scripts
│
└── frontend/                              # React.js SPA
    ├── src/
    │   ├── api/                           # Axios client & REST endpoints
    │   ├── components/                    # StatusBadge, LatencyChart, IncidentCard, Header
    │   ├── hooks/                         # useWebSocket, useAuth, useIncidents
    │   ├── pages/                         # Dashboard, EndpointDetails, IncidentRoom, Settings
    │   └── context/                       # AuthContext, NotificationContext
    ├── package.json
    └── tailwind.config.js
```

---

### 7. Architectural Best Practices for Production

1. **High Concurrency Probing**:
   * Use Java 21 Virtual Threads (`newVirtualThreadPerTaskExecutor`) or Spring WebFlux's non-blocking `WebClient`. Probing 1,000 APIs simultaneously will consume minimal memory without exhausting standard OS threads.
2. **Handling Time-Series Growth**:
   * `HEALTH_CHECK_LOGS` table will grow rapidly (e.g., 100 endpoints polled every 30s generates ~288,000 rows/day).
   * Partition `HEALTH_CHECK_LOGS` by month in PostgreSQL, or aggregate checks into hourly/daily summary tables (`hourly_metrics_rollup`) and prune raw pings older than 30 or 60 days.
3. **Preventing Alert Storms**:
   * Implement an alerting cooldown window (e.g., notify on initial incident creation, and notify on resolution, but suppress intermediate repetitive failure notifications).
