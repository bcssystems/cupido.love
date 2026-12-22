CREATE TABLE campaigns (
    campaign_id          UUID PRIMARY KEY,
    name                 TEXT        NOT NULL,
    slug                 TEXT        NOT NULL UNIQUE,
    starts_at            TIMESTAMPTZ NOT NULL,
    registration_ends_at TIMESTAMPTZ NOT NULL,
    matching_closes_at   TIMESTAMPTZ NOT NULL,
    twins_release_at     TIMESTAMPTZ NOT NULL,
    timezone             TEXT        NOT NULL,
    status               TEXT        NOT NULL DEFAULT 'DRAFT',
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_campaigns_status
        CHECK (status IN ('DRAFT', 'OPEN', 'CLOSED', 'MATCHING', 'RELEASED', 'ARCHIVED')),
    CONSTRAINT ck_campaigns_timeline
        CHECK (starts_at < registration_ends_at
            AND registration_ends_at <= matching_closes_at
            AND matching_closes_at <= twins_release_at)
);

CREATE INDEX ix_campaigns_status ON campaigns (status);
CREATE INDEX ix_campaigns_release_at ON campaigns (twins_release_at);
CREATE UNIQUE INDEX uq_campaigns_single_open ON campaigns (status) WHERE status = 'OPEN';
