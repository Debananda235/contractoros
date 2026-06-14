# Phase 3 & 4 Design Document

## Phase 3: Quotations & Variations

### Quotations
- Multiple quotations per project (never restricted to one)
- Create in-system OR upload PDF/Word/Excel
- Statuses: DRAFT, SUBMITTED, ACCEPTED, REJECTED, REVISED
- Revision creates new version linked to parent (history preserved)

### Variations
- Types: EXTRA_WORK, REDUCED_WORK, SCOPE_CHANGE, RATE_REVISION
- Append-only history (never deleted or overwritten)

### API
| Method | Path | Description |
|--------|------|-------------|
| GET/POST | `/api/projects/{id}/quotations` | List / create |
| POST | `/api/projects/{id}/quotations/upload` | Upload file |
| PUT | `/api/projects/{id}/quotations/{qid}/status` | Update status |
| POST | `/api/projects/{id}/quotations/{qid}/revise` | Create revision |
| GET/POST | `/api/projects/{id}/variations` | List / create |

---

## Phase 4: Bills & Payments

### Bills
- Categories: RUNNING, LABOUR, MATERIAL, FINAL, EXTRA_WORK
- Multiple bills per project with optional file attachments

### Project Payments
- Types: CLIENT, SUPPLIER, REFUND, ADJUSTMENT
- Methods: CASH, UPI, BANK_TRANSFER, CHEQUE
- Full payment history (never deleted)

### Financial Summary
`GET /api/projects/{id}/financial-summary`
- totalBilled, totalReceived, totalPayable, outstandingReceivable

### API
| Method | Path | Description |
|--------|------|-------------|
| GET/POST | `/api/projects/{id}/bills` | List / create bill |
| POST | `/api/projects/{id}/bills/upload` | Upload bill document |
| GET/POST | `/api/projects/{id}/payments` | List / record payment |
| GET | `/api/projects/{id}/financial-summary` | Project financials |
