-- Phase 3: Quotations and Variations

CREATE TABLE quotations (
    id                   BIGSERIAL PRIMARY KEY,
    project_id           BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    version              INT            NOT NULL DEFAULT 1,
    quotation_date       DATE           NOT NULL,
    status               VARCHAR(30)    NOT NULL DEFAULT 'DRAFT',
    amount               NUMERIC(14, 2),
    remarks              TEXT,
    source               VARCHAR(20)    NOT NULL DEFAULT 'CREATED',
    parent_quotation_id  BIGINT REFERENCES quotations (id) ON DELETE SET NULL,
    file_name            VARCHAR(255),
    file_path            VARCHAR(500),
    file_type            VARCHAR(100),
    created_at           TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quotations_project ON quotations (project_id);
CREATE INDEX idx_quotations_status ON quotations (status);

CREATE TABLE project_variations (
    id              BIGSERIAL PRIMARY KEY,
    project_id      BIGINT         NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    variation_type  VARCHAR(30)    NOT NULL,
    title           VARCHAR(255)   NOT NULL,
    description     TEXT,
    amount          NUMERIC(14, 2),
    effective_date  DATE           NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_variations_project ON project_variations (project_id);
