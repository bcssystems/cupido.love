CREATE TABLE cupido_notifications (
    notification_id UUID PRIMARY KEY,
    user_id         UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    notification_type TEXT      NOT NULL,
    title           TEXT        NOT NULL,
    body            TEXT        NOT NULL,
    campaign_id     UUID        REFERENCES campaigns (campaign_id) ON DELETE SET NULL,
    match_id        UUID        REFERENCES matching_results (match_id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    read_at         TIMESTAMPTZ,
    CONSTRAINT ck_cupido_notifications_type
        CHECK (notification_type IN ('TWIN_RELEASED', 'MATCH_RATED', 'CAMPAIGN_CHANGED')),
    CONSTRAINT ck_cupido_notifications_title CHECK (length(trim(title)) BETWEEN 1 AND 150),
    CONSTRAINT ck_cupido_notifications_body CHECK (length(trim(body)) BETWEEN 1 AND 1000)
);

CREATE INDEX ix_cupido_notifications_user_created
    ON cupido_notifications (user_id, created_at DESC);
CREATE INDEX ix_cupido_notifications_unread
    ON cupido_notifications (user_id, read_at)
    WHERE read_at IS NULL;
