-- Phase 1: Authentication, Roles, Projects, Dynamic Participants

CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    company_name    VARCHAR(255),
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE project_statuses (
    id            BIGSERIAL PRIMARY KEY,
    owner_id      BIGINT REFERENCES users (id) ON DELETE CASCADE,
    name          VARCHAR(100) NOT NULL,
    color         VARCHAR(20),
    sort_order    INT          NOT NULL DEFAULT 0,
    is_system     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (owner_id, name)
);

CREATE TABLE projects (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    site_address    TEXT,
    start_date      DATE,
    end_date        DATE,
    status_id       BIGINT       NOT NULL REFERENCES project_statuses (id),
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_projects_owner ON projects (owner_id);
CREATE INDEX idx_projects_status ON projects (status_id);

CREATE TABLE persons (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    email           VARCHAR(255),
    phone           VARCHAR(20),
    company         VARCHAR(255),
    address         TEXT,
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_persons_owner ON persons (owner_id);

CREATE TABLE project_participants (
    id                BIGSERIAL PRIMARY KEY,
    project_id        BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    person_id         BIGINT       NOT NULL REFERENCES persons (id) ON DELETE CASCADE,
    participant_type  VARCHAR(50)  NOT NULL,
    notes             TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (project_id, person_id, participant_type)
);

CREATE INDEX idx_participants_project ON project_participants (project_id);
CREATE INDEX idx_participants_person ON project_participants (person_id);

-- Seed system roles
INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'System administrator with full access'),
    ('CONTRACTOR', 'Primary contractor account owner');

-- Seed default project statuses (system-wide, owner_id NULL)
INSERT INTO project_statuses (owner_id, name, color, sort_order, is_system) VALUES
    (NULL, 'Planning', '#6366f1', 1, TRUE),
    (NULL, 'Active', '#22c55e', 2, TRUE),
    (NULL, 'On Hold', '#f59e0b', 3, TRUE),
    (NULL, 'Completed', '#3b82f6', 4, TRUE),
    (NULL, 'Cancelled', '#ef4444', 5, TRUE);
