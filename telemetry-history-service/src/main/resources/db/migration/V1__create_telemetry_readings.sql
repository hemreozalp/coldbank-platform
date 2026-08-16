CREATE TABLE telemetry_readings (
    reading_id UUID PRIMARY KEY,
    shipment_id UUID NOT NULL,
    device_id VARCHAR(100) NOT NULL,
    temperature NUMERIC(8, 3) NOT NULL,
    humidity NUMERIC(6, 3) NOT NULL,
    latitude NUMERIC(10, 7) NOT NULL,
    longitude NUMERIC(10, 7) NOT NULL,
    battery_level NUMERIC(6, 3) NOT NULL,
    door_open BOOLEAN NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    event_id UUID NOT NULL UNIQUE,
    persisted_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_telemetry_shipment_recorded
    ON telemetry_readings (shipment_id, recorded_at);
