--liquibase formatted sql

--changeset stanislav.ananchenko:passport-table
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '${database.defaultSchemaName}' AND table_name = 'passport'

CREATE TABLE "${database.defaultSchemaName}".passport (
    id UUID PRIMARY KEY NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    client_id UUID NOT NULL,
    issued_by VARCHAR(200) NOT NULL,
    series VARCHAR(20) NOT NULL,
    number VARCHAR(20) NOT NULL,
    division_code VARCHAR(20) NOT NULL,
    date_of_birth DATE NOT NULL,
    date_of_issue DATE NOT NULL,
    create_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true
);

ALTER TABLE "${database.defaultSchemaName}".passport
ADD CONSTRAINT fk_passport_client
FOREIGN KEY (client_id) REFERENCES "${database.defaultSchemaName}".client(id);