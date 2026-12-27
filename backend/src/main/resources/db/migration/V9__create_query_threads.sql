CREATE TABLE query_thread (
                              id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              request_id       BIGINT       NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                              subject          VARCHAR(150) NOT NULL,
                              status           VARCHAR(10)  NOT NULL DEFAULT 'OPEN',
                              escalated        BOOLEAN      NOT NULL DEFAULT FALSE,
                              escalated_at     TIMESTAMPTZ,
                              created_by       BIGINT       NOT NULL REFERENCES app_user (id),
                              created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
                              last_activity_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
                              message_count    INTEGER      NOT NULL DEFAULT 0,
                              CONSTRAINT ck_query_thread_status CHECK (status IN ('OPEN', 'ANSWERED', 'RESOLVED'))
);

CREATE INDEX idx_query_thread_request ON query_thread (request_id, last_activity_at DESC);
CREATE INDEX idx_query_thread_inbox ON query_thread (status, escalated);

CREATE TABLE query_message (
                               id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               thread_id     BIGINT        NOT NULL REFERENCES query_thread (id) ON DELETE CASCADE,
                               author_id     BIGINT        NOT NULL REFERENCES app_user (id),
                               body          VARCHAR(2000) NOT NULL,
                               attachment_id BIGINT        REFERENCES attachment (id),
                               created_at    TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_query_message_thread ON query_message (thread_id, created_at);