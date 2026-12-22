CREATE TABLE partner_pairs (
    pair_id       UUID PRIMARY KEY,
    owner_user_id UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    partner_user_id UUID      REFERENCES users (user_id) ON DELETE SET NULL,
    code_hash     TEXT        NOT NULL UNIQUE,
    status        TEXT        NOT NULL DEFAULT 'PENDING',
    expires_at    TIMESTAMPTZ NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    linked_at     TIMESTAMPTZ,
    CONSTRAINT ck_partner_pairs_status CHECK (status IN ('PENDING', 'ACTIVE', 'CLOSED')),
    CONSTRAINT ck_partner_pairs_distinct_users CHECK (partner_user_id IS NULL OR owner_user_id <> partner_user_id)
);

CREATE TABLE partner_answers (
    answer_id         UUID PRIMARY KEY,
    pair_id           UUID        NOT NULL REFERENCES partner_pairs (pair_id) ON DELETE CASCADE,
    respondent_user_id UUID       NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    subject_user_id   UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    question_id       UUID        NOT NULL REFERENCES questions (question_id),
    answer_value      JSONB       NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_partner_answers_response UNIQUE (pair_id, respondent_user_id, subject_user_id, question_id)
);

CREATE INDEX ix_partner_pairs_owner ON partner_pairs (owner_user_id, created_at DESC);
CREATE INDEX ix_partner_pairs_partner ON partner_pairs (partner_user_id, created_at DESC);
CREATE INDEX ix_partner_answers_pair ON partner_answers (pair_id);
