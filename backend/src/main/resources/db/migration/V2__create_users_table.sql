CREATE TABLE users (
                       id            UUID         PRIMARY KEY DEFAULT uuidv7(),
                       email         VARCHAR(254) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       name          VARCHAR(120) NOT NULL,
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       deleted_at    TIMESTAMPTZ,

                       CONSTRAINT uk_users_email UNIQUE (email),
                       CONSTRAINT ck_users_email_lowercase CHECK (email = lower(email))
);