# Phase 5, 6 & 8 Design

## Phase 5 — Expenses, Materials, Profit

### Expenses
- Per-project expense tracking (category, description, amount, date, payment method)
- `GET/POST /api/projects/{id}/expenses`

### Materials
- Track materials with quantity, unit cost, responsibility (CONTRACTOR / CLIENT / SUPPLIER)
- Optional supplier link to contacts
- Only CONTRACTOR responsibility counts toward project cost / profit
- `GET/POST /api/projects/{id}/materials`

### Profit Calculation
Extended financial summary:

```
netProfit = totalReceived - totalPayable - totalExpenses - totalMaterialCost - totalLabourCost
```

Labour cost = sum of attendance earnings for the project (wage × attendance multiplier).

---

## Phase 6 — Progress, Documents, Timeline

### Work Progress
- Record site progress entries with title, percent (0–100), date
- Latest percent shown on project detail
- `GET/POST /api/projects/{id}/progress`, `GET .../progress/latest`

### Documents & Photos
- Unified `project_documents` table with `docType`: DOCUMENT or PHOTO
- File upload via multipart to `documents/{projectId}/` subfolder
- `GET/POST /api/projects/{id}/documents`, `POST .../documents/upload`

### Activity Timeline
- Append-only `activity_timeline` for major events
- Auto-recorded on expense, material, progress, document create
- `GET /api/projects/{id}/timeline`, `GET /api/timeline` (owner-wide, recent 50)

---

## Phase 8 — Dashboard & Reports

### Dashboard Summary
`GET /api/dashboard/summary`:
- Active projects count
- Total outstanding receivable (all projects)
- Total pending labour payments
- 5 most recent timeline events

### Reports
- `GET /api/reports/project-profitability` — per-project net profit breakdown
- `GET /api/reports/labour-balances` — labourers with outstanding balance > 0

---

## Phase 7 (Deferred)
Labour, Client, and Engineer portals require separate auth identities linked to labourers/contacts. Not included in this release.

## Migration
- PostgreSQL: `V5__phase5_6_expenses_materials_progress.sql`
- H2 dev: `migration-h2/V5__phase5_6_expenses_materials_progress.sql`
