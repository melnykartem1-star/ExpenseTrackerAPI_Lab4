ALTER TABLE users
    ADD COLUMN username VARCHAR(100),
    ADD COLUMN password_hash VARCHAR(255),
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'user';

UPDATE users
SET username = 'legacy_user_' || id,
    password_hash = 'disabled'
WHERE username IS NULL;

ALTER TABLE users
    ALTER COLUMN username SET NOT NULL,
    ALTER COLUMN password_hash SET NOT NULL,
    ADD CONSTRAINT uq_users_username UNIQUE (username);

ALTER TABLE categories
    ADD COLUMN user_id BIGINT REFERENCES users(id) ON DELETE CASCADE;