CREATE TABLE audit_events (
    event_id        UUID PRIMARY KEY,
    actor_user_id   UUID REFERENCES users (user_id) ON DELETE SET NULL,
    action          TEXT        NOT NULL,
    target_type     TEXT        NOT NULL,
    target_id       UUID,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_audit_events_action CHECK (action IN (
        'PROFILE_UPDATED', 'INVITATION_CREATED', 'INVITATION_REVOKED',
        'PARTNER_PAIR_JOINED', 'TWIN_BLOCKED', 'TWIN_REPORTED', 'TWIN_RATED')),
    CONSTRAINT ck_audit_events_target_type CHECK (length(trim(target_type)) BETWEEN 1 AND 80)
);

CREATE INDEX ix_audit_events_actor_created ON audit_events (actor_user_id, created_at DESC);
CREATE INDEX ix_audit_events_action_created ON audit_events (action, created_at DESC);
