# Phase 2 Design Document

## Scope

Labour Management, Attendance System, and Labour Settlement — including advances and payments needed for settlement calculations.

---

## Database Schema

```
users
  └── labourers
        ├── labour_assignments ─── projects
        ├── labour_attendance ─── projects
        ├── labour_advances ───── projects (optional)
        └── labour_payments ───── projects (optional)
```

### Tables

| Table | Purpose |
|-------|---------|
| `labourers` | Worker profiles with daily wage rate |
| `labour_assignments` | Site assignments (many-to-many) |
| `labour_attendance` | Daily attendance — **never deleted**, only created/updated |
| `labour_advances` | Advance payments taken by labourer |
| `labour_payments` | Settlement payments made to labourer |

### Settlement Formula

```
Outstanding = Total Attendance Earnings − Total Advances − Total Payments

Earnings per day:
  FULL_DAY  = wage_rate × 1.0
  HALF_DAY  = wage_rate × 0.5
  ABSENT    = 0
```

---

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/labourers` | List labourers with outstanding balance |
| POST | `/api/labourers` | Create labourer |
| GET | `/api/labourers/{id}` | Labourer dashboard (assignments included) |
| PUT | `/api/labourers/{id}` | Update labourer |
| POST | `/api/labourers/{id}/assignments` | Assign to project |
| DELETE | `/api/labourers/{id}/assignments/{assignmentId}` | Deactivate assignment |
| GET/POST | `/api/labourers/{id}/attendance` | List / record attendance |
| GET/POST | `/api/labourers/{id}/advances` | List / record advance |
| GET/POST | `/api/labourers/{id}/payments` | List / record payment |
| GET | `/api/labourers/{id}/settlement` | **One-click final settlement** |

---

## Frontend Pages

| Route | Page |
|-------|------|
| `/labourers` | Labour list with outstanding balances |
| `/labourers/new` | Add labourer |
| `/labourers/:id` | Personal dashboard + settlement button |
| `/labourers/:id/edit` | Edit labourer |
