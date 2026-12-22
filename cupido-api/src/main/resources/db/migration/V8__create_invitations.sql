CREATE TABLE invitations (
    invitation_id  UUID PRIMARY KEY,
    owner_user_id  UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    campaign_id    UUID        NOT NULL REFERENCES campaigns (campaign_id) ON DELETE CASCADE,
    token_hash     TEXT        NOT NULL UNIQUE,
    expires_at     TIMESTAMPTZ NOT NULL,
    max_responses  INTEGER     NOT NULL DEFAULT 10,
    response_count INTEGER     NOT NULL DEFAULT 0,
    revoked_at     TIMESTAMPTZ,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_invitations_max_responses CHECK (max_responses BETWEEN 1 AND 50),
    CONSTRAINT ck_invitations_response_count CHECK (response_count >= 0 AND response_count <= max_responses)
);

CREATE INDEX ix_invitations_owner_created
    ON invitations (owner_user_id, created_at DESC);
CREATE INDEX ix_invitations_campaign ON invitations (campaign_id);
CREATE INDEX ix_invitations_expires_at ON invitations (expires_at);
