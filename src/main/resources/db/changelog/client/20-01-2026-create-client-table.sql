--liquibase formatted sql

--changeset stanislav.ananchenko:client-table
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '${database.defaultSchemaName}' AND table_name = 'client'

CREATE TABLE "${database.defaultSchemaName}".client (
    id UUID PRIMARY KEY NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50),
    inn VARCHAR(12) NOT NULL UNIQUE,
    snils VARCHAR(14) NOT NULL UNIQUE,
    create_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);