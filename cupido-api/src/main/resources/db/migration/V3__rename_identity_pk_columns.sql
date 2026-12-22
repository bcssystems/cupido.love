-- Align primary key names with the identity entities (V1 and V2 are already applied).
-- Postgres updates the foreign keys that point to these columns on its own.
ALTER TABLE users         RENAME COLUMN id TO user_id;
ALTER TABLE auth_sessions RENAME COLUMN id TO auth_session_id;
