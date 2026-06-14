# Phase 7 Design — Stakeholder Portals

## Overview

Three read-focused portals for stakeholders linked to existing labourers or contacts:

| Portal | Role | Linked entity | Sees |
|--------|------|---------------|------|
| Labour | `LABOUR` | `labourers` | Attendance, payments, settlement, assignments |
| Client | `CLIENT` | `persons` | Projects (as CLIENT participant), bills, payments, progress, documents |
| Engineer | `ENGINEER` | `persons` | Projects (as ENGINEER participant), quotations, variations, progress, documents |

## Portal Access (Contractor)

Contractors enable portal logins from:
- **Labour detail** → Portal Access card
- **Contact edit** → Portal Access card (choose Client or Engineer)

```
POST   /api/labourers/{id}/portal-access   { email, password }
GET    /api/labourers/{id}/portal-access
DELETE /api/labourers/{id}/portal-access

POST   /api/persons/{id}/portal-access     { email, password, portalType: CLIENT|ENGINEER }
GET    /api/persons/{id}/portal-access
DELETE /api/persons/{id}/portal-access
```

Creates a dedicated user with a single portal role (not CONTRACTOR). Revoking deletes the user.

## Database

`portal_profiles` links users to labourers or persons:

- `portal_type`: LABOUR, CLIENT, ENGINEER
- One profile per labourer / person (unique constraints)

Migration: `V6__phase7_portals.sql`

## Portal APIs

All require JWT with matching role (`@PreAuthorize`).

### Labour — `/api/portal/labour`
- `GET /dashboard`, `/assignments`, `/attendance`, `/advances`, `/payments`, `/settlement`

### Client — `/api/portal/client`
- `GET /projects`, `/projects/{id}`, `/projects/{id}/bills|payments|progress|documents`

### Engineer — `/api/portal/engineer`
- `GET /projects`, `/projects/{id}`, `/projects/{id}/quotations|variations|progress|documents`

## Frontend Routing

After login, users are redirected by `portalType`:
- Contractors → `/`
- Labour → `/portal/labour`
- Client → `/portal/client`
- Engineer → `/portal/engineer`

Portal users cannot access the contractor app (and vice versa).

## Auth

`AuthResponse.UserResponse` includes optional `portalType` for routing.
