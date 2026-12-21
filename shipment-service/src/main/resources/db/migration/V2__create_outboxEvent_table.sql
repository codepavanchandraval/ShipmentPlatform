CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    aggregated_id UUID NOT NULL,
    topic varchar(100) NOT NULL,
    event_key varchar(100) NOT NULL,
    payload varchar(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMPTZ
);