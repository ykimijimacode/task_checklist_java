DROP INDEX index_users_on_email;

CREATE UNIQUE INDEX index_users_on_email
    ON users (email)
    WHERE discarded_at IS NULL;