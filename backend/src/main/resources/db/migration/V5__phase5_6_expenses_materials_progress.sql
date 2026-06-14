-- Phase 5: Expenses and Material Tracking

CREATE TABLE expenses (
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    category        VARCHAR(50),
    description     VARCHAR(255)   NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL,
    expense_date    DATE           NOT NULL,
    payment_method  VARCHAR(30)    NOT NULL DEFAULT 'CASH',
    notes           TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_expenses_project ON expenses (project_id);

CREATE TABLE materials (
    id                  BIGSERIAL PRIMARY KEY,
    project_id          BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    name                VARCHAR(255)   NOT NULL,
    quantity            NUMERIC(12, 3),
    unit                VARCHAR(30),
    unit_cost           NUMERIC(14, 2),
    total_cost          NUMERIC(14, 2),
    responsibility      VARCHAR(30)    NOT NULL DEFAULT 'CONTRACTOR',
    supplier_person_id  BIGINT REFERENCES persons (id) ON DELETE SET NULL,
    notes               TEXT,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_materials_project ON materials (project_id);

-- Phase 6: Work Progress, Documents, Timeline

CREATE TABLE work_progress (
    id                BIGSERIAL PRIMARY KEY,
    project_id        BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    progress_percent  INT          NOT NULL DEFAULT 0,
    reported_date     DATE         NOT NULL,
    notes             TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_progress_project ON work_progress (project_id);

CREATE TABLE project_documents (
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    doc_type        VARCHAR(20)  NOT NULL DEFAULT 'DOCUMENT',
    title           VARCHAR(255),
    file_name       VARCHAR(255),
    file_path       VARCHAR(500),
    file_type       VARCHAR(100),
    category        VARCHAR(50),
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_documents_project ON project_documents (project_id);

CREATE TABLE activity_timeline (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    project_id      BIGINT REFERENCES projects (id) ON DELETE CASCADE,
    event_type      VARCHAR(50)  NOT NULL,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    reference_type  VARCHAR(50),
    reference_id    BIGINT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_timeline_owner ON activity_timeline (owner_id);
CREATE INDEX idx_timeline_project ON activity_timeline (project_id);
CREATE INDEX idx_timeline_created ON activity_timeline (created_at DESC);
