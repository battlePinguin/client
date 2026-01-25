--liquibase formatted sql

--changeset stanislav.ananchenko:address-fix-table
ALTER TABLE "${database.defaultSchemaName}".address ALTER COLUMN address_type TYPE VARCHAR;