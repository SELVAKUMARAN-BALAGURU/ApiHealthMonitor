# API Sentinel — Detailed Technical Report

**API Sentinel** (*Monitor. Detect. Resolve.*) is a full-stack, multi-tenant SaaS platform for automated API health monitoring, SLA latency tracking, real-time incident management, and AI-powered root cause analysis.

---

## 1. Tech Stack & Rationale

### Backend
| Technology | Version / Library | Why It Is Used |
|---|---|---|
| **Java** | Java 21 (compiled with `--release 21`) | Modern LTS runtime with virtual-thread-ready HTTP client (`java.net.http.HttpClient`), text blocks, and strong type safety. |
| **Spring Boot** | `3.3.5` | Rapid production-grade REST, security, scheduling, and WebSocket configuration. |
| **Spring Web & WebFlux (`WebClient`)** | `spring-boot-starter-web`, `spring-boot-starter-webflux` | `spring-boot-starter-web` serves REST APIs; `WebClient` performs non-blocking HTTP health probes with per-monitor timeouts. |
| **Spring Security + JJWT** | `spring-boot-starter-security`, `jjwt 0.12.6` | Stateless JWT authentication, BCrypt password hashing, and role-based access control (`ADMIN`, `DEVELOPER`, `VIEWER`). |
| **Spring Data JPA + Hibernate** | `spring-boot-starter-data-jpa` | Clean repository abstraction over PostgreSQL and H2 with automatic schema management (`ddl-auto: update`). |
| **PostgreSQL & H2** | `postgresql` (prod), `h2` (dev) | PostgreSQL for persistent cloud deployment (Render); H2 in PostgreSQL compatibility mode for zero-setup local dev & unit tests. |
| **Spring WebSocket (STOMP + SockJS)** | `spring-boot-starter-websocket` | Pushes live monitor health updates, incidents, and notifications to connected browsers without page refreshes. |
| **Spring Mail** | `spring-boot-starter-mail` | Dispatches incident outage and recovery alert emails via `JavaMailSender`. |
| **Springdoc OpenAPI** | `springdoc-openapi-starter-webmvc-ui 2.6.0` | Auto-generates interactive Swagger UI (`/swagger-ui.html`) and OpenAPI specs (`/api-docs`). |
| **Docker (Multi-Stage)** | `maven:3.9.9-eclipse-temurin-21` + `eclipse-temurin:21-jre-alpine` | Packages the Spring Boot JAR into a minimal Linux container (`-Xmx384m`) for Render deployment. |

### Frontend
| Technology | Version | Why It Is Used |
|---|---|---|
| **React** | `18.3.1` | Component-based UI with hooks and context for auth and real-time WebSocket state. |
| **Vite** | `5.4.11` | Fast dev server with `/api` and `/ws-endpoint` proxying and optimized production bundling. |
| **Tailwind CSS** | `3.4.15` | Utility-first styling enforcing a consistent light SaaS theme (`#F8FAFC` background, `#2563EB` primary). |
| **React Router DOM** | `7.18.5` | Client-side routing across all 8 pages with `ProtectedRoute` and `PublicOnlyRoute` guards. |
| **Axios** | `1.7.7` | Centralized HTTP client with automatic JWT `Authorization` header injection and `401` redirect handling. |
| **Recharts** | `2.13.3` | Responsive time-series line charts for API latency trends on the Dashboard and Monitor Details pages. |
| **Lucide React** | `0.460.0` | Clean, consistent SVG iconography across navigation, badges, and cards. |
| **STOMP.js + SockJS Client** | `@stomp/stompjs 7.0.0`, `sockjs-client 1.6.1` | Subscribes to `/topic/monitors`, `/topic/incidents`, and `/topic/notifications` for live UI updates. |

---

## 2. Backend Architecture, Files & Core Logic

The backend follows a strict layered architecture under `backend/src/main/java/com/apisentinel/`:

```
Controller  →  Service  →  Repository  →  Database (PostgreSQL / H2)
```

> [!NOTE]
> JPA entities are never exposed directly in REST responses; all endpoints accept and return DTOs.

### Backend File Inventory

#### A. Entry Point & Configuration (`config/`, root)
| File | Key Purpose |
|---|---|
| `ApiSentinelApplication.java` | Main Spring Boot entry point (`@EnableScheduling`, `@EnableAsync`). |
| `AsyncConfig.java` | Configures the `SentinelAsync-` thread pool (`Executor`) so concurrent API health probes do not block the scheduler. |
| `WebSocketConfig.java` | Registers `/ws-endpoint` with SockJS fallback and enables the `/topic` STOMP message broker. |
| `OpenApiConfig.java` | Configures Swagger/OpenAPI metadata and JWT Bearer security scheme. |
| `DataInitializer.java` | Seeds the initial demo organization (`Sentinel Core Engineering`), `ADMIN` (`Alex Chen`) and `DEVELOPER` (`Sara Miller`) users, notification preferences, and 4 sample monitors (`/health/normal`, `/health/slow`, `/health/error`). |

#### B. Entities (`entity/`)
| File | Key Purpose |
|---|---|
| `Organization.java` | Top-level tenant boundary (`id`, `organizationName`, `createdAt`). |
| `User.java` | User account linked to an `Organization` and a `Role`. |
| `Role.java` | Enum: `ADMIN`, `DEVELOPER`, `VIEWER`. |
| `MonitoredApi.java` | Registered API endpoint config (URL, method, expected status, interval, timeout, latency threshold, expected keyword, headers, body, auth type, encrypted credentials, `consecutiveFailures`, `currentStatus`, `isActive`). |
| `MonitoringResult.java` | Time-series health check log (`status`, `httpStatusCode`, `responseTimeMs`, `errorMessage`, `validationPassed`, `checkedAt`), indexed by `(api_id, checked_at DESC)`. |
| `Incident.java` | Incident lifecycle record (`incidentCode`, `severity`, `status`, `assignedUser`, `createdAt`, `acknowledgedAt`, `investigatingAt`, `resolvedAt`, `resolutionNote`). |
| `IncidentComment.java` | Developer investigation comments attached to an incident. |
| `IncidentEvent.java` | Immutable audit trail entries (`INCIDENT_CREATED`, `ACKNOWLEDGED`, `INVESTIGATING`, `DEVELOPER_ASSIGNED`, `AUTO_RESOLVED`, `RESOLVED`). |
| `AiAnalysis.java` | Caches AI Root Cause Analysis (`likelyCause`, `confidence`, `causeCategory`, `troubleshootingStepsJson`, `preventionTipsJson`, `estimatedResolutionTime`) per incident. |
| `Notification.java` | In-app notification records (`title`, `message`, `notificationType`, `isRead`). |
| `UserNotificationPreference.java` | Per-user toggles for `emailEnabled`, `incidentAlerts`, and `recoveryAlerts`. |
| Enums (`ApiStatus`, `AuthType`, `HttpMethodType`, `IncidentSeverity`, `IncidentStatus`) | Strongly-typed domain states (`UP`, `DEGRADED`, `DOWN`, `PAUSED`; `OPEN`, `ACKNOWLEDGED`, `INVESTIGATING`, `RESOLVED`; etc.). |

#### C. Repositories (`repository/`)
`OrganizationRepository`, `UserRepository`, `MonitoredApiRepository`, `MonitoringResultRepository`, `IncidentRepository`, `IncidentCommentRepository`, `IncidentEventRepository`, `AiAnalysisRepository`, `NotificationRepository`, `UserNotificationPreferenceRepository`.
- Provide organization-scoped queries, time-windowed aggregations (`AVG`, `MIN`, `MAX` response time), and paginated history lookups.

#### D. Security & Exception Handling (`security/`, `exception/`)
| File | Key Purpose |
|---|---|
| `SecurityConfig.java` | Configures stateless JWT filter chain, CORS (`*` origin patterns), public endpoints (`/api/auth/**`, `/health/**`, `/ws-endpoint/**`, `/swagger-ui/**`), and `ADMIN`-only `DELETE /api/monitors/**`. |
| `JwtUtils.java` | Signs and validates HMAC-SHA JWTs containing `email`, `userId`, `role`, and `organizationId`. |
| `JwtAuthenticationFilter.java` | Extracts `Bearer` token from each request and populates `SecurityContextHolder`. |
| `UserDetailsImpl.java` / `UserDetailsServiceImpl.java` | Bridges `User` + `Role` (`ROLE_ADMIN`, `ROLE_DEVELOPER`, `ROLE_VIEWER`) into Spring Security. |
| `SecurityUtils.java` | Extracts the authenticated user and `organizationId` directly from the JWT security context so backend services never trust client-supplied tenant IDs. |
| `SSRFValidator.java` | Blocks non-HTTP(S) schemes, `localhost`, loopback, cloud metadata (`169.254.169.254`, `metadata.google.internal`), and private/link-local DNS resolutions (toggleable via `app.monitoring.ssrf-protection-enabled`). |
| `GlobalExceptionHandler.java` | `@RestControllerAdvice` mapping validation, bad request, unauthorized, forbidden, security policy, and not-found exceptions into clean JSON error payloads. |

#### E. Controllers, Services & Scheduler (`controller/`, `service/`, `scheduler/`, `websocket/`, `dto/`)
| Layer | Files | Key Purpose |
|---|---|---|
| **Controllers** | `AuthController`, `MonitorController`, `IncidentController`, `DashboardController`, `NotificationController`, `SettingsController`, `MockTargetController` | REST endpoints under `/api/*` plus `/health/{normal,slow,error,timeout,unhealthy}` demo targets. |
| **Services** | `AuthService`, `MonitorService`, `MonitoringEngineService`, `IncidentService`, `AiAnalysisService`, `DashboardService`, `NotificationService`, `SettingsService` | Core business logic, transactions, analytics, incident state machine, and AI integration. |
| **Scheduler** | `MonitoringScheduler.java` | Polls active monitors every 3 seconds and dispatches due checks asynchronously. |
| **WebSocket** | `WebSocketService.java` | Broadcasts `MonitorResponse`, `IncidentResponse`, and `NotificationDto` payloads over STOMP. |

### Core Backend Logic Explained

```mermaid
flowchart TD
    A["MonitoringScheduler (@Scheduled every 3s)"] -->|"isDue(lastChecked + intervalSeconds) & inFlight lock"| B["Async Executor (SentinelAsync-)"]
    B --> C["MonitoringEngineService.executeProbe()"]
    C -->|"WebClient HTTP call + latency timer"| D{"Evaluate Response"}
    D -->|"Timeout / Conn Error / Bad Status / Missing Keyword"| E["Status = DOWN"]
    D -->|"Status & Keyword OK, Latency > Threshold"| F["Status = DEGRADED"]
    D -->|"Status & Keyword OK, Latency <= Threshold"| G["Status = UP"]
    E --> H["consecutiveFailures++"]
    H -->|"consecutiveFailures >= 3"| I["IncidentService.createAutomaticIncident()"]
    I -->|"No existing OPEN/ACK/INVESTIGATING incident"| J["Save Incident + Event + Notify + WebSocket"]
    F --> K["Reset consecutiveFailures & autoResolveIncident()"]
    G --> K
```

1. **Dynamic Per-Monitor Scheduling & Concurrency**:
   - `MonitoringScheduler` runs every `3000ms`, checks `isDue(api, now)` against each API's individual `intervalSeconds`, and uses a `ConcurrentHashMap.newKeySet()` (`inFlightMonitors`) so the same monitor never runs twice concurrently while slow APIs don't block fast ones.
2. **Health Check Evaluation**:
   - `MonitoringEngineService` measures execution duration, validates HTTP status against `expectedStatus`, checks `expectedKeyword` in the response body when configured, and compares latency against `latencyThreshold` to classify results as `UP`, `DEGRADED`, or `DOWN`.
3. **Automatic Incident Detection & Auto-Recovery**:
   - At **3 consecutive `DOWN` checks**, `IncidentService.createAutomaticIncident()` checks `findFirstByApiIdAndStatusIn` (preventing duplicate open incidents for the same outage episode), generates an `INC-xxxx` code, logs an `INCIDENT_CREATED` timeline event, triggers notifications, and broadcasts via WebSocket.
   - When a subsequent check succeeds (`UP` or `DEGRADED`), `consecutiveFailures` resets to `0` and any open incident is automatically resolved with an `AUTO_RESOLVED` timeline event.
4. **Incident State Machine**:
   - Enforces `OPEN → ACKNOWLEDGED → INVESTIGATING → RESOLVED`, recording immutable `IncidentEvent` rows and developer `IncidentComment` notes at every transition.
5. **Organization-Scoped Filtering**:
   - Every query scopes by `securityUtils.getCurrentOrganizationId()`. In `IncidentService.getIncidents()`, status, severity, and keyword filtering are applied cleanly in Java so queries behave identically across both H2 and PostgreSQL.

---

## 3. Frontend Architecture & Files

The React frontend lives under `frontend/src/` and uses a clean light SaaS theme (`#F8FAFC` background, `#2563EB` primary, `rounded-2xl` white cards, Inter font, Lucide icons).

### Core Setup, API & Context (`src/`, `api/`, `context/`)
| File | Key Purpose |
|---|---|
| `main.jsx` | Mounts `<App />` into `#root` and loads `index.css`. |
| `index.css` | Configures Tailwind CSS and explicit light-theme input/body colors (`#F8FAFC`, `#0f172a`). |
| `App.jsx` | Defines React Router routes, `ProtectedRoute` (wraps authenticated pages in `<Layout />`), and `PublicOnlyRoute` (redirects logged-in users to `/dashboard`). |
| `api/client.js` | Axios instance configured with `VITE_API_BASE_URL` (empty in dev for Vite proxy, Render URL in production), JWT Bearer interceptor, and `401` auto-logout redirect. |
| `context/AuthContext.jsx` | Manages `user`, `token`, `login()`, `register()`, `logout()`, and `updateUser()`, synced with `localStorage` and `/api/auth/me`. |
| `context/WebSocketContext.jsx` | Connects via SockJS + STOMP to `${VITE_API_BASE_URL}/ws-endpoint` when authenticated and exposes `connected`, `latestMonitor`, `latestIncident`, and `latestNotification`. |

### Reusable Components (`src/components/`)
| File | Key Purpose |
|---|---|
| `Layout.jsx` | Persistent sidebar (`Dashboard`, `API Monitors`, `Incidents`, `Settings`), live monitoring node indicator, top bar with notification bell popover, user menu, and logout. |
| `AddMonitorModal.jsx` | Modal form for creating or editing a monitor (URL, method, expected status, interval, timeout, latency threshold, expected keyword, headers, body, auth type). |
| `AiAnalysisCard.jsx` | Displays cached or freshly generated AI Root Cause Analysis on an incident (category/confidence badges, estimated resolution time, likely cause, numbered troubleshooting steps, prevention tips). |
| `ResolveIncidentModal.jsx` | Modal requiring a post-mortem `resolutionNote` when manually resolving an incident. |
| `StatusBadge.jsx`, `SeverityBadge.jsx`, `IncidentStatusBadge.jsx` | Consistent color-coded status pills across tables and detail pages. |

### 8 Application Pages (`src/pages/`)
| Route | File | Key Purpose |
|---|---|---|
| `/login` | `LoginPage.jsx` | Email/password login form, validation, remember-me toggle, and quick-fill demo account buttons. |
| `/register` | `RegisterPage.jsx` | Registration form (`fullName`, `email`, `organizationName`, `password`, `confirmPassword`) with client & server validation feedback. |
| `/dashboard` | `DashboardPage.jsx` | 4 summary KPI cards (`Total`, `Operational`, `Degraded`, `Down`), Recharts latency trend (`1H`, `24H`, `7D`), API Status table, and latest 3 incidents; auto-refreshes via WebSocket. |
| `/monitors` | `MonitorsPage.jsx` | Filterable/searchable monitor inventory with live WebSocket row updates and quick actions (Test Now, Details, Edit, Pause/Resume, Delete). |
| `/monitors/:id` | `MonitorDetailsPage.jsx` | Full monitor config, uptime/latency/check summary cards, Recharts latency chart (`1H`/`24H`/`7D`/`30D`), paginated check history table, and incident history. |
| `/incidents` | `IncidentsPage.jsx` | Summary cards (`Open`, `Critical`, `Resolved`), status & severity filters, keyword search, and live-updating incident table. |
| `/incidents/:id` | `IncidentDetailsPage.jsx` | Incident metadata, failure diagnostics, **`AiAnalysisCard`**, immutable audit timeline, developer assignment dropdown, investigation comments, and Acknowledge / Investigate / Resolve actions. |
| `/settings` | `SettingsPage.jsx` | Profile update, password change, notification toggles (`emailEnabled`, `incidentAlerts`, `recoveryAlerts`), and default monitoring preferences. |

---

## 4. AI Services & Email Services Integration

### A. AI Root Cause Analysis (`AiAnalysisService`)
- **Purpose**: Explains *why* an API incident occurred and provides actionable troubleshooting steps and prevention tips.
- **Dual-Provider Architecture** (configured in [application.yml](file:///D:/Api_Health_Monitor/backend/src/main/resources/application.yml#L34-L41)):
  - **Local Ollama (`AI_PROVIDER=ollama`, default locally)**: Calls `http://localhost:11434/api/generate` using `llama3:8b` with `"format": "json"`, `"keep_alive": "10m"`, and a 180s timeout + retry on transient 500s.
  - **Google Gemini (`AI_PROVIDER=gemini`, recommended for cloud/Render)**: Calls Gemini REST API (`gemini-4-hydrogen` default, configurable via `GEMINI_MODEL` and `GEMINI_API_KEY` loaded from `.env` or environment variables) with automatic retry on `503`/`429`.
- **How Data Flows**:
  1. `GET /api/incidents/{id}/ai-analysis` checks `ai_analyses` table for a cached analysis.
  2. `POST /api/incidents/{id}/ai-analysis` gathers the incident details and last 10 `MonitoringResult` rows, **sanitizes the endpoint URL** (strips query parameters/tokens), builds a structured SRE prompt, parses the JSON response, and persists it in `AiAnalysis`.

### B. Email & Real-Time Notification Service (`NotificationService`)
- **In-App + WebSocket Alerts**: Whenever an incident is created or auto-resolved, `NotificationService` saves a `Notification` row for each user in the organization (respecting `incidentAlerts` / `recoveryAlerts` preferences) and pushes it via `WebSocketService` to `/topic/notifications`.
- **Email Alerts (`JavaMailSender`)**:
  - When a user has `emailEnabled = true`, `NotificationService` sends formatted outage (`[CRITICAL ALERT]`) and recovery (`[RECOVERED]`) emails asynchronously (`@Async`) with incident code, API name, severity, failure reason, and timestamp.
  - Configured via `spring.mail` (`localhost:1025` for MailHog in local dev; SMTP failures are caught and logged as `WARN` so they never interrupt monitoring or incident creation).

---

## 5. How API Sentinel Stands Out

1. **AI-Assisted Incident Triage (Dual Local/Cloud LLM)**: Unlike traditional uptime tools that only alert `"500 Error"`, API Sentinel inspects recent latency and status patterns using **local Ollama (`llama3:8b`) or Gemini** and caches structured root-cause steps directly inside each incident.
2. **Per-Monitor Dynamic Scheduling + Non-Blocking Concurrency**: Each API runs on its own configured interval (`intervalSeconds`) using an async thread pool and an `inFlightMonitors` lock — slow or timing-out APIs never stall other monitors or cause duplicate probes.
3. **Zero-Refresh Real-Time Operations**: STOMP over SockJS streams probe updates, new incidents, and notifications live to the Dashboard, Monitors list, Incidents list, and Notification Bell.
4. **Full Incident State Machine & Audit Trail**: Combines uptime monitoring with an ITIL-style incident workflow (`OPEN → ACKNOWLEDGED → INVESTIGATING → RESOLVED`), developer assignment, resolution post-mortems, and immutable event timelines.
5. **Security-First Design**: Enforces JWT-backed multi-tenant organization isolation on every backend query, role-based monitor deletion (`ADMIN` only), credential hiding in DTOs, and **SSRF protection** (`SSRFValidator`) against loopback, private subnets, and cloud metadata endpoints.
6. **Cloud-Ready Hybrid Deployment**: Runs zero-config locally with H2 + Ollama, and deploys cleanly to **Render (Docker + PostgreSQL + Gemini)** and **Vercel (Vite SPA)** using environment variables.

---

## 6. Deployment & Verification Summary

- **Root & Subfolder `.gitignore`**: Excludes `.env*`, `.tools/`, `target/`, `node_modules/`, and `dist/` while keeping all source and build manifests tracked.
- **Render (Backend)**: [backend/Dockerfile](file:///D:/Api_Health_Monitor/backend/Dockerfile) + dynamic `${PORT:8080}`, `postgres` profile env vars, and `DataInitializer` dynamic port probing.
- **Vercel (Frontend)**: `VITE_API_BASE_URL` support in [client.js](file:///D:/Api_Health_Monitor/frontend/src/api/client.js) and [WebSocketContext.jsx](file:///D:/Api_Health_Monitor/frontend/src/context/WebSocketContext.jsx), plus SPA routing in [frontend/vercel.json](file:///D:/Api_Health_Monitor/frontend/vercel.json).
- **Verified**: Backend unit/integration suite passes **9/9** tests (`IncidentServiceTest`, `MonitoringEngineServiceTest`, `SecurityAndAuthTest`), and frontend production bundle builds cleanly via `npx vite build`.

---

## 7. Built-In Test APIs & How `UP`, `DEGRADED`, and `DOWN` Are Simulated

To demonstrate and test the monitoring engine without relying on external third-party failures, [MockTargetController.java](file:///D:/Api_Health_Monitor/backend/src/main/java/com/apisentinel/controller/MockTargetController.java) exposes 5 public (`/health/**`) mock endpoints in `SecurityConfig.java`:

| Endpoint | Simulated Behavior / Manual Fault | HTTP Status Returned | Resulting Monitor Status |
|---|---|---|---|
| `GET /health/normal` | Responds immediately with `{"status": "UP", "message": "Service operating nominally"}` | `200 OK` | **`UP` (Operational)** — matches `expectedStatus = 200` and stays well below `latencyThreshold` |
| `GET /health/slow` | Sleeps `1500ms` (`Thread.sleep(1500)`) before returning `{"status": "DEGRADED", "message": "Service under elevated load", "delayMs": 1500}` | `200 OK` | **`DEGRADED`** — HTTP `200` succeeds, but `1500ms` response time breaches the monitor's `800ms` `latencyThreshold` |
| `GET /health/error` | Immediately returns an error payload: `{"status": "ERROR", "error": "Database connection pool exhausted"}` | `500 Internal Server Error` | **`DOWN`** — `500` does not match `expectedStatus = 200`, incrementing `consecutiveFailures` and triggering an automatic `CRITICAL` incident at `>= 3` failures |
| `GET /health/timeout` | Sleeps `10,000ms` (`Thread.sleep(10000)`) before returning `200 OK` | Timeout (no response within 5s) | **`DOWN`** — `WebClient` aborts at the monitor's `5s` `timeoutSeconds` limit and records a timeout error |
| `GET /health/unhealthy` | Returns `{"status": "DOWN", "error": "Service unavailable during scheduled maintenance"}` | `503 Service Unavailable` | **`DOWN`** — `503` does not match `expectedStatus = 200` |

### How These Are Wired Into the Pre-Seeded Demo Monitors

In [DataInitializer.java](file:///D:/Api_Health_Monitor/backend/src/main/java/com/apisentinel/config/DataInitializer.java#L89-L156), 4 sample monitors are automatically seeded on startup using `http://localhost:<server.port>`:

1. **Auth & Token Service** → `/health/normal` (`interval: 15s`, `latencyThreshold: 500ms`) → stays **`UP`**.
2. **Payment Gateway Engine** → `/health/normal` (`interval: 25s`, `latencyThreshold: 400ms`) → stays **`UP`**.
3. **Notification Worker** → `/health/slow` (`interval: 20s`, `latencyThreshold: 800ms`) → stays **`DEGRADED`** because `1500ms > 800ms`.
4. **Inventory Sync Service** → `/health/error` (`interval: 15s`, `consecutiveFailures` seeded at `3`) → returns `500` on its first scheduled probe, hits `consecutiveFailures >= 3`, and automatically generates a **`CRITICAL` Incident** (`INC-xxxx`).

> [!NOTE]
> `app.monitoring.ssrf-protection-enabled` is set to `false` in [application.yml](file:///D:/Api_Health_Monitor/backend/src/main/resources/application.yml#L33) so the monitoring engine is permitted to probe these local `http://localhost:<port>/health/*` mock endpoints during development and demo deployments.
