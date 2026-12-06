CREATE TABLE users
(
    id         UUID PRIMARY KEY,
    username   VARCHAR(50)              NOT NULL UNIQUE,
    password   VARCHAR(255)             NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notes
(
    id         UUID PRIMARY KEY,
    user_id    UUID                     NOT NULL,
    title      VARCHAR(255)             NOT NULL,
    content    TEXT,
    latitude   DOUBLE PRECISION,
    longitude  DOUBLE PRECISION,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notes_user
        FOREIGN KEY (user_id) REFERENCES users (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_note_coordinates CHECK (
        (latitude IS NULL AND longitude IS NULL)
            OR
        (
            latitude BETWEEN -90 AND 90
                AND longitude BETWEEN -180 AND 180
            )
        )
);

CREATE INDEX idx_notes_user_id ON notes (user_id);