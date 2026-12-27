CREATE TABLE test_standard (
                               id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               code      VARCHAR(60)  NOT NULL,
                               title     VARCHAR(200) NOT NULL,
                               category  VARCHAR(30)  NOT NULL,
                               active    BOOLEAN      NOT NULL DEFAULT TRUE,
                               CONSTRAINT uq_test_standard_code_category UNIQUE (code, category),
                               CONSTRAINT ck_test_standard_category CHECK (category IN (
                                                                                        'CONDUCTED_EMISSIONS', 'RADIATED_EMISSIONS', 'RADIATED_IMMUNITY',
                                                                                        'CONDUCTED_IMMUNITY', 'TRANSIENTS', 'ESD_MAGNETIC', 'REGULATORY'))
);

CREATE INDEX idx_test_standard_category ON test_standard (category);