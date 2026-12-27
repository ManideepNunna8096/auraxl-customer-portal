CREATE TABLE attachment (
                            id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            request_id    BIGINT       NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                            category      VARCHAR(12)  NOT NULL,
                            original_name VARCHAR(255) NOT NULL,
                            content_type  VARCHAR(100) NOT NULL,
                            size_bytes    BIGINT       NOT NULL,
                            storage_key   VARCHAR(80)  NOT NULL UNIQUE,
                            sha256        VARCHAR(64)  NOT NULL,
                            uploaded_by   BIGINT       NOT NULL REFERENCES app_user (id),
                            removed       BOOLEAN      NOT NULL DEFAULT FALSE,
                            created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            CONSTRAINT ck_attachment_size CHECK (size_bytes > 0),
                            CONSTRAINT ck_attachment_category CHECK (category IN (
                                                                                  'SPEC_SHEET', 'DRAWING', 'TEST_PLAN', 'REPORT', 'RAW_DATA', 'OTHER'))
);

CREATE INDEX idx_attachment_request ON attachment (request_id, created_at DESC);