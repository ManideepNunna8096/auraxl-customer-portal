CREATE TABLE organization (
                              id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              name       VARCHAR(150) NOT NULL UNIQUE,
                              org_type   VARCHAR(20)  NOT NULL,
                              city       VARCHAR(80),
                              created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
                              CONSTRAINT ck_organization_type CHECK (org_type IN ('INTERNAL', 'CUSTOMER'))
);

CREATE TABLE app_user (
                          id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          org_id        BIGINT       NOT NULL REFERENCES organization (id),
                          full_name     VARCHAR(120) NOT NULL,
                          email         VARCHAR(180) NOT NULL,
                          password_hash VARCHAR(100) NOT NULL,
                          role          VARCHAR(20)  NOT NULL,
                          enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          CONSTRAINT ck_app_user_role CHECK (role IN ('CUSTOMER', 'ENGINEER', 'ADMIN'))
);

CREATE UNIQUE INDEX uq_app_user_email ON app_user (lower(email));
CREATE INDEX idx_app_user_org ON app_user (org_id);