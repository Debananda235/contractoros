# Phase 1 Design Document

## Scope

Phase 1 establishes the foundation: authentication, system roles, project management, and a flexible participant system that supports optional, dynamic project stakeholders.

---

## 1. Database Schema

```
users ──────────────┐
  │                 │
  └── user_roles ─── roles
  │
  ├── projects ─── project_statuses
  │       │
  │       └── project_participants ─── persons
  │
  └── persons (contacts owned by contractor)
```

### Tables

| Table | Purpose |
|-------|---------|
| `users` | Contractor accounts (login) |
| `roles` | System access roles (ADMIN, CONTRACTOR) |
| `user_roles` | User ↔ Role mapping |
| `project_statuses` | Configurable project statuses (system + custom) |
| `projects` | Construction sites / projects |
| `persons` | Reusable contacts (clients, engineers, etc.) |
| `project_participants` | Person assigned to project with a role type |

### Key Design Decisions

1. **Separate `users` vs `persons`** — Login accounts (contractors) are distinct from project stakeholders who may never use the system.
2. **Configurable statuses** — `project_statuses` supports system defaults plus contractor-specific custom statuses. No hardcoded workflow.
3. **Multi-role support** — Unique constraint on `(project_id, person_id, participant_type)` allows the same person to hold multiple roles on one project (e.g. Client + Engineer).
4. **Optional participants** — No required participant types; a project can have zero engineers, multiple suppliers, etc.

---

## 2. Entities

| Entity | Module | Notes |
|--------|--------|-------|
| `User` | auth | Extends `AuditableEntity`, many-to-many with `Role` |
| `Role` | role | ADMIN, CONTRACTOR |
| `Project` | project | Owned by contractor (`owner_id`) |
| `ProjectStatus` | project | System or custom per contractor |
| `Person` | participant | Contact directory |
| `ProjectParticipant` | participant | Assignment with `ParticipantType` enum |
| `ParticipantType` | participant | CLIENT, ENGINEER, SUPERVISOR, SUPPLIER, ARCHITECT, CONSULTANT, OTHER |

---

## 3. DTOs

### Auth
- `RegisterRequest`, `LoginRequest`, `AuthResponse`

### Projects
- `CreateProjectRequest`, `UpdateProjectRequest`, `ProjectResponse`
- `CreateProjectStatusRequest`, `ProjectStatusResponse`

### Participants
- `CreatePersonRequest`, `UpdatePersonRequest`, `PersonResponse`
- `AssignParticipantRequest`, `ProjectParticipantResponse`

All request DTOs use Jakarta Validation annotations.

---

## 4. API Design

### Authentication (`/api/auth`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/register` | Public | Create contractor account |
| POST | `/login` | Public | JWT login |
| GET | `/me` | JWT | Current user profile |

### Roles (`/api/roles`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List system roles |

### Projects (`/api/projects`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List projects (optional `?statusId=`) |
| POST | `/` | JWT | Create project |
| GET | `/{id}` | JWT | Get project |
| PUT | `/{id}` | JWT | Update project |
| DELETE | `/{id}` | JWT | Delete project |

### Project Statuses (`/api/project-statuses`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List available statuses |
| POST | `/` | JWT | Create custom status |

### Contacts (`/api/persons`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List contacts |
| POST | `/` | JWT | Create contact |
| GET | `/{id}` | JWT | Get contact |
| PUT | `/{id}` | JWT | Update contact |
| DELETE | `/{id}` | JWT | Delete contact |

### Project Participants (`/api/projects/{projectId}/participants`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List participants |
| POST | `/` | JWT | Assign participant |
| DELETE | `/{participantId}` | JWT | Remove assignment |

### Participant Types (`/api/participant-types`)
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | JWT | List available types |

---

## 5. React Pages

| Route | Page | Description |
|-------|------|-------------|
| `/login` | LoginPage | Contractor sign in |
| `/register` | RegisterPage | New contractor registration |
| `/` | DashboardPage | Overview: project counts, recent projects |
| `/projects` | ProjectsPage | Project list with status filter |
| `/projects/new` | ProjectFormPage | Create project |
| `/projects/:id` | ProjectDetailPage | Project details + participant management |
| `/projects/:id/edit` | ProjectFormPage | Edit project |
| `/persons` | PersonsPage | Contact directory |
| `/persons/new` | PersonFormPage | Create contact |
| `/persons/:id/edit` | PersonFormPage | Edit contact |

---

## 6. Folder Structure

### Backend (Modular Monolith)

```
com.contractoros/
├── ContractorOsApplication.java
├── common/
│   ├── dto/ApiResponse.java
│   ├── entity/AuditableEntity.java
│   ├── exception/
│   └── security/
├── config/
│   ├── JpaConfig.java
│   └── SecurityConfig.java
└── modules/
    ├── auth/       (controller, dto, entity, mapper, repository, service)
    ├── role/
    ├── project/
    └── participant/
```

Each module follows: **Controller → Service → Repository → Entity**, with **DTOs** for API boundary and **Mappers** for conversion.

### Frontend

```
src/
├── api/           # Axios client + API modules
├── components/
│   └── layout/    # AppLayout (sidebar + topbar)
├── contexts/      # AuthContext
├── pages/
│   ├── auth/
│   ├── dashboard/
│   ├── projects/
│   └── participants/
├── routes/        # ProtectedRoute
├── theme/
├── App.jsx
└── main.jsx
```

---

## 7. Security

- **JWT Bearer tokens** — Stateless authentication
- **BCrypt** password hashing
- **Multi-tenant by owner** — All projects, persons, and assignments scoped to `owner_id` (current contractor)
- **CORS** — Configured for `localhost:5173` and `localhost:3000`

---

## 8. Default Seed Data

**Roles:** ADMIN, CONTRACTOR

**Project Statuses:** Planning, Active, On Hold, Completed, Cancelled

New registrations automatically receive the CONTRACTOR role.

---

## 9. Example Flows

### Flow A: Contractor + Client only
1. Create contact "Rajesh Kumar" (person)
2. Create project "House Renovation"
3. Assign Rajesh as CLIENT

### Flow B: Same person, multiple roles
1. Create contact "Dr. Mehta"
2. Create project "Clinic Extension"
3. Assign Dr. Mehta as CLIENT
4. Assign Dr. Mehta as ENGINEER (second assignment, same person)

### Flow C: Custom status
1. POST `/api/project-statuses` with `{ "name": "Awaiting Approval", "color": "#9333ea" }`
2. Use new status when creating/updating projects

---

## 10. Out of Scope (Phase 1)

- Labour management
- Quotations, bills, payments
- Dashboard financial metrics
- Activity timeline
- File uploads
- Portals for external stakeholders

These are planned for Phases 2–8.
