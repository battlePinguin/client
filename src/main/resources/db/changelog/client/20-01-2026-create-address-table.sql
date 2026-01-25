--liquibase formatted sql

--changeset stanislav.ananchenko:address-table
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '${database.defaultSchemaName}' AND table_name = 'address'

CREATE TABLE "${database.defaultSchemaName}".address (
    id UUID PRIMARY KEY NOT NULL,
    client_id UUID NOT NULL,
    postal_code VARCHAR(10) NOT NULL,
    region VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL,
    street VARCHAR(50) NOT NULL,
    house VARCHAR(50) NOT NULL,
    housing VARCHAR(10),
    building VARCHAR(10),
    flat VARCHAR(10),
    create_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_date_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    address_type VARCHAR(8) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true
);

ALTER TABLE "${database.defaultSchemaName}".address
ADD CONSTRAINT fk_address_client
FOREIGN KEY (client_id) REFERENCES "${database.defaultSchemaName}".client(id);