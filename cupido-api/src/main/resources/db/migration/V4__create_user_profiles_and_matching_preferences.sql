CREATE TABLE user_profiles (
    profile_id              UUID PRIMARY KEY,
    user_id                 UUID        NOT NULL UNIQUE REFERENCES users (user_id) ON DELETE CASCADE,
    birth_date              DATE        NOT NULL,
    city                    TEXT        NOT NULL,
    country                 TEXT        NOT NULL,
    gender_identity         TEXT        NOT NULL,
    sexual_orientation      TEXT        NOT NULL,
    instagram_username      TEXT,
    instagram_visible       BOOLEAN     NOT NULL DEFAULT FALSE,
    same_city_only          BOOLEAN     NOT NULL DEFAULT FALSE,
    matching_enabled        BOOLEAN     NOT NULL DEFAULT FALSE,
    profile_completed       BOOLEAN     NOT NULL DEFAULT TRUE,
    sensitive_data_consent  BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_user_profiles_instagram_visibility
        CHECK (instagram_visible = FALSE OR instagram_username IS NOT NULL),
    CONSTRAINT ck_user_profiles_instagram_length
        CHECK (instagram_username IS NULL OR char_length(instagram_username) <= 100)
);

CREATE TABLE user_profile_preferred_genders (
    profile_id      UUID NOT NULL REFERENCES user_profiles (profile_id) ON DELETE CASCADE,
    gender_identity TEXT NOT NULL,
    PRIMARY KEY (profile_id, gender_identity)
);

CREATE INDEX ix_user_profiles_city ON user_profiles (city);
CREATE INDEX ix_user_profiles_matching_enabled ON user_profiles (matching_enabled);
