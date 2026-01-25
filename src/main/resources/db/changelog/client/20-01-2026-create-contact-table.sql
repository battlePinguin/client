--liquibase formatted sql

--changeset stanislav.ananchenko:contact-table
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '${database.defaultSchemaName}' AND table_name = 'contact'

CREATE TABLE "${database.defaultSchemaName}".contact (
    id UUID PRIMARY KEY NOT NULL,
    client_id UUID NOT NULL,
    email VARCHAR(200),
    phone VARCHAR(30) NOT NULL UNIQUE,
    is_push BOOLEAN NOT NULL DEFAULT false,
    is_email BOOLEAN NOT NULL DEFAULT false,
    create_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE "${database.defaultSchemaName}".contact
ADD CONSTRAINT fk_contact_client
FOREIGN KEY (client_id) REFERENCES "${database.defaultSchemaName}".client(id);