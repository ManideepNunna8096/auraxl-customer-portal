CREATE TABLE password_reset_token (
                                      id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                      user_id     BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
                                      token_hash  VARCHAR(64)  NOT NULL UNIQUE,
                                      expires_at  TIMESTAMPTZ  NOT NULL,
                                      used        BOOLEAN      NOT NULL DEFAULT FALSE,
                                      created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_password_reset_user ON password_reset_token (user_id);

CREATE TABLE notification (
                              id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              user_id     BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
                              title       VARCHAR(150) NOT NULL,
                              message     VARCHAR(500) NOT NULL,
                              link        VARCHAR(200),
                              is_read     BOOLEAN      NOT NULL DEFAULT FALSE,
                              created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_notification_user_unread ON notification (user_id, is_read, created_at DESC);