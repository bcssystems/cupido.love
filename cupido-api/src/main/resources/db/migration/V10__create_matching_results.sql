CREATE TABLE matching_results (
    match_id                    UUID PRIMARY KEY,
    campaign_id                 UUID        NOT NULL REFERENCES campaigns (campaign_id) ON DELETE CASCADE,
    first_user_id               UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    second_user_id              UUID        NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    personality_first_to_second NUMERIC(5,2) NOT NULL,
    values_first_to_second      NUMERIC(5,2) NOT NULL,
    interests_first_to_second   NUMERIC(5,2) NOT NULL,
    expectations_first_to_second NUMERIC(5,2) NOT NULL,
    lifestyle_first_to_second   NUMERIC(5,2) NOT NULL,
    dating_first_to_second      NUMERIC(5,2) NOT NULL,
    personality_second_to_first NUMERIC(5,2) NOT NULL,
    values_second_to_first      NUMERIC(5,2) NOT NULL,
    interests_second_to_first   NUMERIC(5,2) NOT NULL,
    expectations_second_to_first NUMERIC(5,2) NOT NULL,
    lifestyle_second_to_first   NUMERIC(5,2) NOT NULL,
    dating_second_to_first      NUMERIC(5,2) NOT NULL,
    score_first_to_second       NUMERIC(5,2) NOT NULL,
    score_second_to_first       NUMERIC(5,2) NOT NULL,
    final_score                 NUMERIC(5,2) NOT NULL,
    status                      TEXT        NOT NULL DEFAULT 'CALCULATED',
    calculated_at               TIMESTAMPTZ NOT NULL DEFAULT now(),
    released_at                 TIMESTAMPTZ,
    CONSTRAINT uq_matching_results_pair UNIQUE (campaign_id, first_user_id, second_user_id),
    CONSTRAINT ck_matching_results_distinct_users CHECK (first_user_id <> second_user_id),
    CONSTRAINT ck_matching_results_status CHECK (status IN ('CALCULATED', 'RELEASED')),
    CONSTRAINT ck_matching_results_scores CHECK (
        personality_first_to_second BETWEEN 0 AND 100
        AND values_first_to_second BETWEEN 0 AND 100
        AND interests_first_to_second BETWEEN 0 AND 100
        AND expectations_first_to_second BETWEEN 0 AND 100
        AND lifestyle_first_to_second BETWEEN 0 AND 100
        AND dating_first_to_second BETWEEN 0 AND 100
        AND personality_second_to_first BETWEEN 0 AND 100
        AND values_second_to_first BETWEEN 0 AND 100
        AND interests_second_to_first BETWEEN 0 AND 100
        AND expectations_second_to_first BETWEEN 0 AND 100
        AND lifestyle_second_to_first BETWEEN 0 AND 100
        AND dating_second_to_first BETWEEN 0 AND 100
        AND score_first_to_second BETWEEN 0 AND 100
        AND score_second_to_first BETWEEN 0 AND 100
        AND final_score BETWEEN 0 AND 100
    )
);

CREATE INDEX ix_matching_results_campaign_score
    ON matching_results (campaign_id, final_score DESC);
CREATE INDEX ix_matching_results_first_user ON matching_results (campaign_id, first_user_id);
CREATE INDEX ix_matching_results_second_user ON matching_results (campaign_id, second_user_id);
