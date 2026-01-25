--liquibase formatted sql

--changeset stanislav.ananchenko:outbox-table
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '${database.defaultSchemaName}' AND table_name = 'outbox_event'

CREATE TABLE "${database.defaultSchemaName}".outbox_event (
    id UUID PRIMARY KEY NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    event_type VARCHAR(64) NOT NULL,
    aggregate_id UUID NOT NULL,
    payload JSONB NOT NULL,
    status VARCHAR(16) NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_error TEXT
);

CREATE INDEX idx_outbox_status_next_attempt ON "${database.defaultSchemaName}".outbox_event (status, next_attempt_at);

CREATE INDEX idx_outbox_created_at ON "${database.defaultSchemaName}".outbox_event (created_at);