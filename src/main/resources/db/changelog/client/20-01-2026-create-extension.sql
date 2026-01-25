--liquibase formatted sql

--changeset stanislav.ananchenko:create-extension-pgcrypto
CREATE EXTENSION IF NOT EXISTS pgcrypto;