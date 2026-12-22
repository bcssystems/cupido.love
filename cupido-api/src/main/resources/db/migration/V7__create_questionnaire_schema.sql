CREATE TABLE questions (
    question_id UUID PRIMARY KEY,
    code        TEXT        NOT NULL UNIQUE,
    prompt      TEXT        NOT NULL,
    question_type TEXT      NOT NULL,
    category    TEXT        NOT NULL,
    active      BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_questions_type
        CHECK (question_type IN ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'SCALE', 'SHORT_TEXT', 'PLACE')),
    CONSTRAINT ck_questions_category
        CHECK (category IN ('PERSONALITY', 'VALUES', 'INTERESTS', 'ROMANTIC_EXPECTATIONS', 'LIFESTYLE', 'DATING_PREFERENCES'))
);

CREATE TABLE question_options (
    option_id   UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES questions (question_id) ON DELETE CASCADE,
    option_key  TEXT NOT NULL,
    label       TEXT NOT NULL,
    sort_order  INTEGER NOT NULL,
    CONSTRAINT uq_question_options_key UNIQUE (question_id, option_key),
    CONSTRAINT ck_question_options_sort_order CHECK (sort_order > 0)
);

CREATE TABLE campaign_questions (
    campaign_question_id UUID PRIMARY KEY,
    campaign_id         UUID    NOT NULL REFERENCES campaigns (campaign_id) ON DELETE CASCADE,
    question_id         UUID    NOT NULL REFERENCES questions (question_id),
    display_order       INTEGER NOT NULL,
    required            BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_campaign_questions_question UNIQUE (campaign_id, question_id),
    CONSTRAINT uq_campaign_questions_order UNIQUE (campaign_id, display_order),
    CONSTRAINT ck_campaign_questions_order CHECK (display_order > 0)
);

CREATE INDEX ix_questions_active ON questions (active);
CREATE INDEX ix_campaign_questions_campaign_order
    ON campaign_questions (campaign_id, display_order);
