CREATE SEQUENCE request_no_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE test_request (
                              id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              request_no         VARCHAR(20)   NOT NULL UNIQUE,
                              org_id             BIGINT        NOT NULL REFERENCES organization (id),
                              created_by         BIGINT        NOT NULL REFERENCES app_user (id),
                              engineer_id        BIGINT        REFERENCES app_user (id),
                              title              VARCHAR(150)  NOT NULL,
                              eut_name           VARCHAR(150)  NOT NULL,
                              eut_description    VARCHAR(4000) NOT NULL,
                              priority           VARCHAR(10)   NOT NULL DEFAULT 'NORMAL',
                              status             VARCHAR(20)   NOT NULL DEFAULT 'SUBMITTED',
                              target_report_date DATE,
                              version            BIGINT        NOT NULL DEFAULT 0,
                              created_at         TIMESTAMPTZ   NOT NULL DEFAULT now(),
                              updated_at         TIMESTAMPTZ   NOT NULL DEFAULT now(),
                              CONSTRAINT ck_test_request_priority CHECK (priority IN ('NORMAL', 'HIGH', 'URGENT')),
                              CONSTRAINT ck_test_request_status CHECK (status IN (
                                                                                  'SUBMITTED', 'UNDER_REVIEW', 'NEEDS_INFO', 'QUOTED', 'APPROVED', 'SCHEDULED',
                                                                                  'IN_TESTING', 'DEBUGGING', 'REPORTING', 'REPORT_DELIVERED', 'CLOSED',
                                                                                  'REJECTED', 'CANCELLED'))
);

CREATE INDEX idx_test_request_org ON test_request (org_id);
CREATE INDEX idx_test_request_status ON test_request (status);
CREATE INDEX idx_test_request_created ON test_request (created_at DESC);

CREATE TABLE request_voltage_class (
                                       request_id    BIGINT      NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                                       voltage_class VARCHAR(10) NOT NULL,
                                       PRIMARY KEY (request_id, voltage_class),
                                       CONSTRAINT ck_request_voltage_class CHECK (voltage_class IN ('LV', 'HV', 'EV'))
);

CREATE TABLE request_interface (
                                   request_id     BIGINT      NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                                   interface_type VARCHAR(20) NOT NULL,
                                   PRIMARY KEY (request_id, interface_type),
                                   CONSTRAINT ck_request_interface CHECK (interface_type IN (
                                                                                             'CAN', 'CAN_FD', 'LIN', 'ETHERNET', 'ADAS_SENSOR', 'OTHER'))
);

CREATE TABLE request_standard (
                                  request_id  BIGINT NOT NULL REFERENCES test_request (id) ON DELETE CASCADE,
                                  standard_id BIGINT NOT NULL REFERENCES test_standard (id),
                                  PRIMARY KEY (request_id, standard_id)
);

CREATE INDEX idx_request_standard_standard ON request_standard (standard_id);