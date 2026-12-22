CREATE TABLE user_blocks (
    block_id         UUID PRIMARY KEY,
    blocker_user_id  UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    blocked_user_id  UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_blocks_pair UNIQUE (blocker_user_id, blocked_user_id),
    CONSTRAINT ck_user_blocks_distinct_users CHECK (blocker_user_id <> blocked_user_id)
);

CREATE TABLE twin_reports (
    report_id        UUID PRIMARY KEY,
    match_id         UUID        NOT NULL REFERENCES matching_results (match_id) ON DELETE CASCADE,
    reporter_user_id UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    reason           TEXT        NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_twin_reports_reporter_match UNIQUE (match_id, reporter_user_id),
    CONSTRAINT ck_twin_reports_reason CHECK (length(trim(reason)) BETWEEN 1 AND 1000)
);

CREATE TABLE twin_ratings (
    rating_id        UUID PRIMARY KEY,
    match_id         UUID        NOT NULL REFERENCES matching_results (match_id) ON DELETE CASCADE,
    rater_user_id    UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    rating           SMALLINT    NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_twin_ratings_rater_match UNIQUE (match_id, rater_user_id),
    CONSTRAINT ck_twin_ratings_rating CHECK (rating BETWEEN 1 AND 5)
);

CREATE INDEX ix_user_blocks_blocked ON user_blocks (blocked_user_id);
CREATE INDEX ix_twin_reports_match ON twin_reports (match_id);
CREATE INDEX ix_twin_ratings_match ON twin_ratings (match_id);
