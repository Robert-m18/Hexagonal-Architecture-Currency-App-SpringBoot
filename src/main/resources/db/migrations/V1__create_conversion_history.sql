--liquibase formatted sql

--changeset robertM:001-create-conversion-history
CREATE TABLE conversion_history (
                                    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    currency   VARCHAR(3)     NOT NULL,
                                    amount     NUMERIC(19, 4) NOT NULL,
                                    rate       NUMERIC(19, 6) NOT NULL,
                                    result_pln NUMERIC(19, 2) NOT NULL,
                                    created_at TIMESTAMPTZ    NOT NULL
);