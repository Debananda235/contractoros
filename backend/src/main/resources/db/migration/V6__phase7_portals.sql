-- Phase 7: Labour, Client, Engineer Portals

INSERT INTO roles (name, description) VALUES
    ('LABOUR', 'Labour portal user'),
    ('CLIENT', 'Client portal user'),
    ('ENGINEER', 'Engineer portal user');

CREATE TABLE portal_profiles (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    owner_id        BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    portal_type     VARCHAR(20)  NOT NULL,
    labourer_id     BIGINT UNIQUE REFERENCES labourers (id) ON DELETE CASCADE,
    person_id       BIGINT UNIQUE REFERENCES persons (id) ON DELETE CASCADE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_portal_link CHECK (
        (portal_type = 'LABOUR' AND labourer_id IS NOT NULL AND person_id IS NULL)
        OR (portal_type IN ('CLIENT', 'ENGINEER') AND person_id IS NOT NULL AND labourer_id IS NULL)
    )
);

CREATE INDEX idx_portal_profiles_owner ON portal_profiles (owner_id);
CREATE INDEX idx_portal_profiles_labourer ON portal_profiles (labourer_id);
CREATE INDEX idx_portal_profiles_person ON portal_profiles (person_id);
