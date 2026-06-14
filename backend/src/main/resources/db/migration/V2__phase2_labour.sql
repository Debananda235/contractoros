-- Phase 2: Labour Management, Attendance, Advances, Payments, Settlement

CREATE TABLE labourers (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(255)   NOT NULL,
    phone           VARCHAR(20),
    address         TEXT,
    wage_rate       NUMERIC(12, 2) NOT NULL DEFAULT 0,
    notes           TEXT,
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_labourers_owner ON labourers (owner_id);

CREATE TABLE labour_assignments (
    id              BIGSERIAL PRIMARY KEY,
    labourer_id     BIGINT       NOT NULL REFERENCES labourers (id) ON DELETE CASCADE,
    project_id      BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    assigned_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    notes           TEXT,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (labourer_id, project_id)
);

CREATE INDEX idx_labour_assignments_labourer ON labour_assignments (labourer_id);
CREATE INDEX idx_labour_assignments_project ON labour_assignments (project_id);

CREATE TABLE labour_attendance (
    id              BIGSERIAL PRIMARY KEY,
    labourer_id     BIGINT       NOT NULL REFERENCES labourers (id) ON DELETE CASCADE,
    project_id      BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    attendance_date DATE         NOT NULL,
    attendance_type VARCHAR(20)  NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (labourer_id, project_id, attendance_date)
);

CREATE INDEX idx_attendance_labourer ON labour_attendance (labourer_id);
CREATE INDEX idx_attendance_date ON labour_attendance (attendance_date);

CREATE TABLE labour_advances (
    id              BIGSERIAL PRIMARY KEY,
    labourer_id     BIGINT         NOT NULL REFERENCES labourers (id) ON DELETE CASCADE,
    amount          NUMERIC(12, 2) NOT NULL,
    advance_date    DATE           NOT NULL,
    project_id      BIGINT REFERENCES projects (id) ON DELETE SET NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_advances_labourer ON labour_advances (labourer_id);

CREATE TABLE labour_payments (
    id              BIGSERIAL PRIMARY KEY,
    labourer_id     BIGINT         NOT NULL REFERENCES labourers (id) ON DELETE CASCADE,
    amount          NUMERIC(12, 2) NOT NULL,
    payment_date    DATE           NOT NULL,
    payment_method  VARCHAR(30)    NOT NULL DEFAULT 'CASH',
    project_id      BIGINT REFERENCES projects (id) ON DELETE SET NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_labourer ON labour_payments (labourer_id);
