CREATE TABLE status_history (
                                id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                request_id  BIGINT      NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                                from_status VARCHAR(20),
                                to_status   VARCHAR(20) NOT NULL,
                                changed_by  BIGINT      NOT NULL REFERENCES app_user (id),
                                remark      VARCHAR(500),
                                changed_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                                CONSTRAINT ck_status_history_from CHECK (from_status IS NULL OR from_status IN (
                                                                                                                'SUBMITTED', 'UNDER_REVIEW', 'NEEDS_INFO', 'QUOTED', 'APPROVED', 'SCHEDULED',
                                                                                                                'IN_TESTING', 'DEBUGGING', 'REPORTING', 'REPORT_DELIVERED', 'CLOSED',
                                                                                                                'REJECTED', 'CANCELLED')),
                                CONSTRAINT ck_status_history_to CHECK (to_status IN (
                                                                                     'SUBMITTED', 'UNDER_REVIEW', 'NEEDS_INFO', 'QUOTED', 'APPROVED', 'SCHEDULED',
                                                                                     'IN_TESTING', 'DEBUGGING', 'REPORTING', 'REPORT_DELIVERED', 'CLOSED',
                                                                                     'REJECTED', 'CANCELLED'))
);

CREATE INDEX idx_status_history_request ON status_history (request_id, changed_at);

-- Give requests created in Phase 3 an opening history entry.
INSERT INTO status_history (request_id, from_status, to_status, changed_by, remark, changed_at)
SELECT id, NULL, status, created_by, 'Request submitted', created_at
FROM test_request;