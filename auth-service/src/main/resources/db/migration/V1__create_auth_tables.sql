-- ============================================================
-- Auth Service - Schema inicial
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE user_credentials (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255),
    display_name    VARCHAR(100) NOT NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE UNIQUE INDEX idx_user_credentials_email ON user_credentials (email);

-- -------------------------------------------------------

CREATE TABLE refresh_tokens (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     UUID         NOT NULL REFERENCES user_credentials(id) ON DELETE CASCADE,
    token       VARCHAR(500) NOT NULL UNIQUE,
    expires_at  TIMESTAMP    NOT NULL,
    revoked     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE UNIQUE INDEX idx_refresh_tokens_token ON refresh_tokens (token);

-- -------------------------------------------------------

CREATE TABLE oauth_providers (
    id              BIGSERIAL    PRIMARY KEY,
    provider_name   VARCHAR(50)  NOT NULL UNIQUE,
    client_id       VARCHAR(500),
    client_secret   VARCHAR(500),
    redirect_uri    VARCHAR(500),
    scopes          VARCHAR(500),
    auth_url        VARCHAR(500),
    token_url       VARCHAR(500),
    user_info_url   VARCHAR(500),
    enabled         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE UNIQUE INDEX idx_oauth_providers_name ON oauth_providers (provider_name);

-- Proveedores por defecto (deshabilitados hasta que se configuren)
INSERT INTO oauth_providers (provider_name, auth_url, token_url, user_info_url, scopes, enabled)
VALUES
    ('google',
     'https://accounts.google.com/o/oauth2/v2/auth',
     'https://oauth2.googleapis.com/token',
     'https://www.googleapis.com/oauth2/v3/userinfo',
     'openid email profile',
     false),
    ('github',
     'https://github.com/login/oauth/authorize',
     'https://github.com/login/oauth/access_token',
     'https://api.github.com/user',
     'read:user user:email',
     false);
