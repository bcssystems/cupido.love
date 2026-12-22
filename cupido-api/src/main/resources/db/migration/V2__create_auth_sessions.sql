CREATE TABLE auth_sessions (
    id           UUID        PRIMARY KEY,
    user_id      UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    refresh_hash VARCHAR(64) NOT NULL,
    current_jti  UUID        NOT NULL,
    expires_at   TIMESTAMPTZ NOT NULL,
    revoked_at   TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uq_auth_sessions_current_jti ON auth_sessions (current_jti);

CREATE UNIQUE INDEX uq_auth_sessions_active_user
    ON auth_sessions (user_id)
    WHERE revoked_at IS NULL;
