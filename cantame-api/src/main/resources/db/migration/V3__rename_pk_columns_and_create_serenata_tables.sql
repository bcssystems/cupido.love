-- 1. Align primary key names with the entities (V1 and V2 are already applied, so they are renamed here).
--    Postgres updates the foreign keys that point to these columns on its own.
ALTER TABLE users         RENAME COLUMN id TO user_id;
ALTER TABLE auth_sessions RENAME COLUMN id TO auth_session_id;


-- 2. Seasons
CREATE TABLE seasons (
    season_id         UUID        PRIMARY KEY,
    slug              TEXT        NOT NULL,
    starts_at         TIMESTAMPTZ NOT NULL,
    receiving_ends_at TIMESTAMPTZ NOT NULL,
    opens_at          TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_seasons_slug UNIQUE (slug),
    CONSTRAINT ck_seasons_timeline
        CHECK (starts_at < receiving_ends_at AND receiving_ends_at <= opens_at)
);


-- 3. Serenades: one per user per season
CREATE TABLE serenades (
    serenade_id     UUID        PRIMARY KEY,
    user_id         UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    season_id       UUID        NOT NULL REFERENCES seasons (season_id),
    slug            TEXT        NOT NULL,
    title           TEXT,
    description     TEXT,
    serenade_status TEXT        NOT NULL DEFAULT 'RECEIVING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    closed_at       TIMESTAMPTZ,
    CONSTRAINT uq_serenades_slug UNIQUE (slug),
    CONSTRAINT uq_serenades_user_season UNIQUE (user_id, season_id),
    CONSTRAINT ck_serenades_status
        CHECK (serenade_status IN ('RECEIVING', 'PREPARING', 'CLOSED')),
    CONSTRAINT ck_serenades_closed_at
        CHECK ((serenade_status = 'CLOSED') = (closed_at IS NOT NULL))
);

-- Serenades that still have to go through the opening process
CREATE INDEX ix_serenades_season_pending
    ON serenades (season_id)
    WHERE serenade_status <> 'CLOSED';


-- 4. Dedications (append-only; only dedication_status changes)
CREATE TABLE dedications (
    dedication_id      UUID        PRIMARY KEY,
    serenade_id        UUID        NOT NULL REFERENCES serenades (serenade_id) ON DELETE CASCADE,
    song_provider      TEXT        NOT NULL,
    song_external_id   TEXT        NOT NULL,
    song_title         TEXT        NOT NULL,
    song_artist        TEXT        NOT NULL,
    song_thumbnail_url TEXT,
    from_name          TEXT,
    message            TEXT,
    dedication_status  TEXT        NOT NULL DEFAULT 'VISIBLE',
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_dedications_status
        CHECK (dedication_status IN ('VISIBLE', 'HIDDEN')),
    CONSTRAINT ck_dedications_song_provider
        CHECK (song_provider IN ('SPOTIFY')),
    CONSTRAINT ck_dedications_from_name_length
        CHECK (char_length(from_name) <= 50),
    CONSTRAINT ck_dedications_message_length
        CHECK (char_length(message) <= 280)
);

-- List a serenade's dedications, newest first (cursor pagination)
CREATE INDEX ix_dedications_serenade_created
    ON dedications (serenade_id, created_at DESC);


-- 5. Notifications
CREATE TABLE notifications (
    notification_id     UUID        PRIMARY KEY,
    user_id             UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    serenade_id         UUID        REFERENCES serenades (serenade_id) ON DELETE CASCADE,
    notification_type   TEXT        NOT NULL,
    notification_status TEXT        NOT NULL DEFAULT 'PENDING',
    attempts            INTEGER     NOT NULL DEFAULT 0,
    last_attempt_at     TIMESTAMPTZ,
    last_attempt_error  TEXT,
    sent_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- One notification per type per serenade. Rows without serenade never collide (NULLs are distinct).
    CONSTRAINT uq_notifications_serenade_type UNIQUE (serenade_id, notification_type),
    CONSTRAINT ck_notifications_type
        CHECK (notification_type IN ('SERENADE_OPENED')),
    CONSTRAINT ck_notifications_status
        CHECK (notification_status IN ('PENDING', 'SENT', 'FAILED')),
    CONSTRAINT ck_notifications_attempts
        CHECK (attempts >= 0),
    CONSTRAINT ck_notifications_sent_at
        CHECK ((notification_status = 'SENT') = (sent_at IS NOT NULL))
);

CREATE INDEX ix_notifications_user_id ON notifications (user_id);

-- Queue read by the sender: only what is still waiting to be delivered
CREATE INDEX ix_notifications_pending
    ON notifications (created_at)
    WHERE notification_status = 'PENDING';
