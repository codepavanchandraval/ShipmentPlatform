CREATE TABLE shipment (
    id UUID PRIMARY KEY,
    reference VARCHAR(100) NOT NULL UNIQUE,
    origin varchar(100) NOT NULL,
    destination varchar(100) NOT NULL,
    weight NUMERIC(10, 2) NOT NULL,
    rate NUMERIC(10, 2) NOT NULL,
    status varchar(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ
);

CREATE INDEX idx_shipment_status
    ON shipment(status);

CREATE INDEX idx_shipment_origin
    ON shipment(origin);

CREATE INDEX idx_shipment_destination
    ON shipment(destination);