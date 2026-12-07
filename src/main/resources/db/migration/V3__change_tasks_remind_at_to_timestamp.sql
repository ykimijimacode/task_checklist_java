ALTER TABLE tasks
    ALTER COLUMN remind_at TYPE TIMESTAMP
    USING remind_at::TIMESTAMP;
    