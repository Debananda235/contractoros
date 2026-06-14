-- Phase 4: Bills and Project Payments

CREATE TABLE bills (
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    bill_number     VARCHAR(50),
    category        VARCHAR(50)    NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL,
    bill_date       DATE           NOT NULL,
    notes           TEXT,
    file_name       VARCHAR(255),
    file_path       VARCHAR(500),
    file_type       VARCHAR(100),
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_bills_project ON bills (project_id);
CREATE INDEX idx_bills_category ON bills (category);

CREATE TABLE project_payments (
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    payment_type    VARCHAR(30)    NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL,
    payment_date    DATE           NOT NULL,
    payment_method  VARCHAR(30)    NOT NULL DEFAULT 'CASH',
    person_id       BIGINT REFERENCES persons (id) ON DELETE SET NULL,
    bill_id         BIGINT REFERENCES bills (id) ON DELETE SET NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_project_payments_project ON project_payments (project_id);
CREATE INDEX idx_project_payments_type ON project_payments (payment_type);
