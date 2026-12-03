# API Sentinel

> **Monitor. Detect. Resolve.**

API Sentinel is an enterprise-grade full-stack SaaS platform designed to continuously monitor the availability, response latency, and reliability of APIs. It periodically executes automated health checks against registered endpoints, measures response times, validates HTTP status codes and response payloads, detects anomalies or delays, and automatically manages the entire incident resolution lifecycle.

---

## 🛠️ Technology Stack & Architecture

- **Backend:**
  - Java 25 (Java 21 bytecode target)
  - Spring Boot 3.3.5
  - Spring Security with Stateless JWT Authentication & BCrypt
  - Spring Data JPA with multi-tenant organization isolation
  - Spring WebFlux (`WebClient`) for non-blocking HTTP health probing
  - Spring WebSocket with STOMP & SockJS for real-time live metrics
  - Spring Mail (JavaMailSender with async alert dispatching)
  - PostgreSQL 16 (production) with zero-setup H2 in-memory mode for development
- **Frontend:**
  - React 18 & Vite 5
  - Tailwind CSS with modern, clean light theme (`#F8FAFC`, `#2563EB`, `#16A34A`, `#DC2626`, `#F59E0B`)
  - Recharts for responsive line charts and performance trends
  - Lucide Icons
  - SockJS & STOMP WebSocket client
  - React Router DOM v6
- **Architecture:** Clean Layered Architecture: `Controller → Service → Repository → Database` with strict DTO boundaries.

---

## 🚀 Quick Start Guide

### 1. One-Click Launch (Windows)
Double-click `start-all.bat` in the root folder, or execute:
```cmd
.\start-all.bat
```
This opens:
1. Spring Boot Backend on **[http://localhost:8080](http://localhost:8080)**
2. React Vite Frontend on **[http://localhost:3000](http://localhost:3000)**

---

### 2. Manual Startup

#### Backend
```powershell
cd d:\Api_Health_Monitor\backend
.\mvnw.cmd spring-boot:run
```
- Swagger OpenAPI Documentation: **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**
- H2 Web Console: **[http://localhost:8080/h2-console](http://localhost:8080/h2-console)** (JDBC URL: `jdbc:h2:mem:apisentinel;DB_CLOSE_DELAY=-1`)
- WebSocket STOMP Endpoint: `ws://localhost:8080/ws-endpoint`

#### Frontend
```powershell
cd d:\Api_Health_Monitor\frontend
npm run dev
```
- Web Application: **[http://localhost:3000](http://localhost:3000)**

---

## 🔐 Seeded Demo Credentials

The platform is pre-seeded with two accounts for testing role-based access control (RBAC):

| Role | Email | Password | Permissions |
|---|---|---|---|
| **Admin** | `admin@apisentinel.com` | `admin123` | Full access: register/delete APIs, assign developers, configure monitoring, resolve incidents |
| **Developer** | `developer@apisentinel.com` | `dev123` | Register APIs, investigate incidents, add comments, resolve incidents |

---

## 💻 Frontend Application Pages (8 Pages)

| Page | Route | Description |
|---|---|---|
| **1. Login Page** | `/login` | Modern branded authentication with JWT token persistence and demo credential quick-fill. |
| **2. Registration Page** | `/register` | Secure registration for new users and organizations with password validation. |
| **3. Dashboard** | `/dashboard` | System overview: 4 summary cards, Recharts response-time trends (1h/24h/7d), API status overview table, and recent incidents feed. |
| **4. API Monitors** | `/monitors` | API management: status filters (All, Operational, Degraded, Down, Paused), search, actions (View, Edit, Pause, Resume, Delete, Test Now), and Add Monitor Modal. |
| **5. API Details** | `/monitors/:id` | Deep inspection: configuration card, 4 performance summary cards (Uptime %, Avg latency, Total checks, Failed checks), Recharts latency chart, paginated check logs, and associated incident history. |
| **6. Incidents** | `/incidents` | Central incident management: 3 summary cards (Open, Critical, Resolved), status & severity filters, search, and incident table. |
| **7. Incident Details** | `/incidents/:id` | Full investigation view: failure diagnostics, target endpoint, expected vs actual status, developer assignment dropdown, immutable audit timeline, investigation comments feed, and resolution modal with post-mortem notes. |
| **8. Settings** | `/settings` | Profile settings (name, email, password change), notification preferences (email alerts toggle, incident alerts toggle, recovery alerts toggle), and monitoring SLA defaults. |

---

## ⚙️ Core Monitoring & Incident Engine

1. **Automated Health Probing:** Dynamic scheduler polls registered endpoints at configurable intervals (e.g. 30s, 60s, 300s).
2. **SLA & Status Detection:**
   - **OPERATIONAL:** Expected HTTP status (e.g. 200 OK), latency within threshold, expected keyword present.
   - **DEGRADED:** Expected HTTP status received, but response time breached the SLA latency threshold.
   - **DOWN:** Unreachable, network timeout, connection refused, or unexpected HTTP error code.
3. **Anomaly & Incident Automation:**
   - **3 Consecutive Failures:** Automatically creates a high/critical severity incident with a unique tracking code (e.g., `INC-202611-0001`).
   - **Auto-Recovery:** When a previously failing API returns to 200 OK, the active incident is automatically resolved and recovery alerts are dispatched.
4. **Audit Timeline & Root Cause Resolution:**
   - Every state transition (`FAILURE_DETECTED`, `INCIDENT_CREATED`, `ACKNOWLEDGED`, `INVESTIGATION_STARTED`, `DEVELOPER_ASSIGNED`, `RESOLVED`) is logged with timestamps and operator details.
   - Developers can collaborate in an investigation comments feed and record formal post-mortem resolution notes upon closure.
5. **Real-time Live Streaming:**
   - Spring STOMP broker broadcasts `/topic/monitor-updates`, `/topic/incident-updates`, and `/topic/notifications` to connected clients without needing manual browser page refreshes.

---

## 🧪 Automated Tests

Run backend unit and integration tests:
```powershell
cd backend
.\mvnw.cmd test
```
All 9 unit tests pass in < 1 second covering security, JWT authentication, non-blocking monitoring engine, SLA calculations, and incident state machines.
