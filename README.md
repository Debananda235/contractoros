# Contractor OS

A flexible Contractor Operating System built with **Spring Boot**, **PostgreSQL**, and **React**. Designed for real-world construction workflows — not rigid ERP patterns.

## Current Status: Phase 7

- **Phase 1:** Authentication, Roles, Projects, Dynamic Participants
- **Phase 2:** Labour Management, Attendance, Advances, Payments, Settlement
- **Phase 3:** Quotations, Uploads, Revisions, Variations
- **Phase 4:** Bills, Project Payments, Financial Summary
- **Phase 5:** Expenses, Material Tracking, Profit Calculation
- **Phase 6:** Work Progress, Documents, Photos, Activity Timeline
- **Phase 7:** Labour, Client, and Engineer Portals
- **Phase 8:** Dashboard Analytics, Reports (notifications/audit deferred)

## Prerequisites

- **Java 21+** (JDK 25 on your machine — auto-detected by startup scripts)
- **Node.js 18+**
- **Docker** (for PostgreSQL)

> Maven is **not** required — the project includes a Maven Wrapper (`mvnw.cmd`).

## Quick Start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

### 2. Start Backend

**Quick start — no PostgreSQL setup required:**

```powershell
cd backend
.\run.ps1 -Dev
```

**With PostgreSQL** (Docker or local install):

```powershell
# 1. Copy and edit your DB password
copy .env.example .env
# Edit .env → set DB_PASSWORD to your postgres password

# 2. Create the database (in psql or pgAdmin):
#    CREATE DATABASE contractoros;

# 3. Start
.\run.ps1
```

API runs at `http://localhost:8080`

### 3. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

UI runs at `http://localhost:5173`

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `JAVA_HOME` | auto-detected | Optional — scripts find JDK automatically |
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | contractoros | Database name |
| `DB_USER` | postgres | Database user |
| `DB_PASSWORD` | postgres | Database password |
| `JWT_SECRET` | (see application.yml) | JWT signing key (min 32 chars for production) |
| `SERVER_PORT` | 8080 | Backend port |

## Maven Wrapper

The backend ships with `mvnw.cmd` (Windows) so you don't need Maven installed globally.

Common commands:

```powershell
cd backend
.\mvnw.cmd compile          # Compile
.\mvnw.cmd spring-boot:run  # Run server
.\mvnw.cmd test             # Run tests
```

## Project Structure

```
contractoros/
├── backend/
│   ├── mvnw.cmd             # Maven Wrapper (Windows)
│   ├── .mvn/wrapper/        # Wrapper config + jar
│   └── src/main/java/com/contractoros/modules/
│       ├── auth/
│       ├── role/
│       ├── project/
│       ├── participant/
│       └── labour/          # Phase 2
├── frontend/
├── docker-compose.yml
└── docs/
    ├── PHASE1_DESIGN.md
    └── PHASE2_DESIGN.md
```

## API Overview

### Phase 1
- `/api/auth/*` — Register, login, profile
- `/api/projects/*` — Project CRUD
- `/api/persons/*` — Contacts
- `/api/projects/{id}/participants` — Dynamic participants

### Phase 2
- `/api/labourers/*` — Labour CRUD + dashboard
- `/api/labourers/{id}/attendance` — Mark attendance (never deleted)
- `/api/labourers/{id}/advances` — Record advances
- `/api/labourers/{id}/payments` — Record payments
- `/api/labourers/{id}/settlement` — **One-click final settlement**

## Development Phases

| Phase | Scope | Status |
|-------|-------|--------|
| 1 | Auth, Roles, Projects, Participants | Complete |
| 2 | Labour, Attendance, Settlement | Complete |
| 3 | Quotations, Variations | **Complete — awaiting approval** |
| 4 | Bills, Payments | **Complete — awaiting approval** |
| 5 | Expenses, Materials, Profit | Pending |
| 6 | Progress, Documents, Timeline | Pending |
| 7 | Portals | Pending |
| 8 | Reports, Analytics | Pending |

## License

Private — All rights reserved.
