ALTER TABLE app_user
    ADD COLUMN approval_status VARCHAR(10) NOT NULL DEFAULT 'APPROVED';

ALTER TABLE app_user
    ADD CONSTRAINT ck_app_user_approval CHECK (approval_status IN ('APPROVED', 'PENDING', 'REJECTED'));

CREATE INDEX idx_app_user_approval ON app_user (approval_status);