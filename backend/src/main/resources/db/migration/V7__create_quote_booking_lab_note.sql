CREATE TABLE quote (
                       id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       request_id  BIGINT        NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                       amount      NUMERIC(12,2) NOT NULL,
                       currency    VARCHAR(3)    NOT NULL DEFAULT 'INR',
                       valid_until DATE          NOT NULL,
                       notes       VARCHAR(1000),
                       status      VARCHAR(12)   NOT NULL DEFAULT 'ISSUED',
                       created_by  BIGINT        NOT NULL REFERENCES app_user (id),
                       created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
                       CONSTRAINT ck_quote_amount CHECK (amount > 0),
                       CONSTRAINT ck_quote_status CHECK (status IN ('ISSUED', 'ACCEPTED', 'SUPERSEDED'))
);

CREATE INDEX idx_quote_request ON quote (request_id);
-- A request can have at most one ISSUED quote at any time.
CREATE UNIQUE INDEX uq_quote_one_issued ON quote (request_id) WHERE status = 'ISSUED';

CREATE TABLE booking (
                         id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         request_id  BIGINT      NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                         engineer_id BIGINT      NOT NULL REFERENCES app_user (id),
                         lab_area    VARCHAR(30) NOT NULL,
                         start_date  DATE        NOT NULL,
                         end_date    DATE        NOT NULL,
                         cancelled   BOOLEAN     NOT NULL DEFAULT FALSE,
                         created_by  BIGINT      NOT NULL REFERENCES app_user (id),
                         created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                         CONSTRAINT ck_booking_dates CHECK (end_date >= start_date),
                         CONSTRAINT ck_booking_area CHECK (lab_area IN (
                                                                        'CONDUCTED_BENCH', 'RADIATED_CHAMBER', 'IMMUNITY_CHAMBER',
                                                                        'TRANSIENT_BENCH', 'ESD_BENCH'))
);

CREATE INDEX idx_booking_request ON booking (request_id);
CREATE INDEX idx_booking_area_dates ON booking (lab_area, start_date, end_date);
CREATE INDEX idx_booking_engineer_dates ON booking (engineer_id, start_date, end_date);

CREATE TABLE lab_note (
                          id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          request_id       BIGINT       NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                          author_id        BIGINT       NOT NULL REFERENCES app_user (id),
                          note_type        VARCHAR(10)  NOT NULL,
                          body             VARCHAR(2000) NOT NULL,
                          customer_visible BOOLEAN      NOT NULL DEFAULT FALSE,
                          created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          CONSTRAINT ck_lab_note_type CHECK (note_type IN ('SETUP', 'TEST', 'DEBUG', 'NOTE'))
);

CREATE INDEX idx_lab_note_request ON lab_note (request_id, created_at DESC);