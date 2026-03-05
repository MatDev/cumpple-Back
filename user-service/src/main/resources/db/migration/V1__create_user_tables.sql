-- ============================================================
-- User Service - Schema inicial
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE couples (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    member_one_id   UUID        NOT NULL UNIQUE,
    member_two_id   UUID        UNIQUE,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_couples_member_one ON couples (member_one_id);
CREATE INDEX idx_couples_member_two ON couples (member_two_id);

-- -------------------------------------------------------

CREATE TABLE user_profiles (
    id              UUID         PRIMARY KEY,
    display_name    VARCHAR(100) NOT NULL,
    avatar_url      VARCHAR(500),
    couple_id       UUID         REFERENCES couples(id) ON DELETE SET NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE INDEX idx_user_profiles_couple_id ON user_profiles (couple_id);

-- -------------------------------------------------------

CREATE TABLE invite_links (
    id                  BIGSERIAL    PRIMARY KEY,
    token               VARCHAR(100) NOT NULL UNIQUE,
    created_by_user_id  UUID         NOT NULL,
    couple_id           UUID         NOT NULL REFERENCES couples(id) ON DELETE CASCADE,
    expires_at          TIMESTAMP    NOT NULL,
    used                BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_invite_links_token ON invite_links (token);
CREATE INDEX idx_invite_links_creator ON invite_links (created_by_user_id);
