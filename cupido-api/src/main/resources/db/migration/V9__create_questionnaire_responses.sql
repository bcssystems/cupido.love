CREATE TABLE questionnaire_submissions (
    submission_id      UUID PRIMARY KEY,
    target_user_id     UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    campaign_id        UUID        NOT NULL REFERENCES campaigns (campaign_id) ON DELETE CASCADE,
    invitation_id      UUID REFERENCES invitations (invitation_id) ON DELETE SET NULL,
    respondent_user_id UUID REFERENCES users (user_id) ON DELETE SET NULL,
    source             TEXT        NOT NULL,
    status             TEXT        NOT NULL DEFAULT 'SUBMITTED',
    submitted_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_questionnaire_submissions_source
        CHECK (source IN ('SELF', 'FRIEND')),
    CONSTRAINT ck_questionnaire_submissions_status
        CHECK (status IN ('SUBMITTED', 'REJECTED')),
    CONSTRAINT ck_questionnaire_submissions_friend_source
        CHECK ((source = 'FRIEND' AND invitation_id IS NOT NULL)
            OR (source = 'SELF' AND invitation_id IS NULL))
);

CREATE TABLE questionnaire_answers (
    answer_id     UUID PRIMARY KEY,
    submission_id UUID NOT NULL REFERENCES questionnaire_submissions (submission_id) ON DELETE CASCADE,
    question_id   UUID NOT NULL REFERENCES questions (question_id),
    answer_value  JSONB NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_questionnaire_answers_question UNIQUE (submission_id, question_id)
);

CREATE UNIQUE INDEX uq_questionnaire_self_submission
    ON questionnaire_submissions (target_user_id, campaign_id)
    WHERE source = 'SELF';
CREATE INDEX ix_questionnaire_submissions_target_campaign
    ON questionnaire_submissions (target_user_id, campaign_id);
CREATE INDEX ix_questionnaire_answers_question ON questionnaire_answers (question_id);
