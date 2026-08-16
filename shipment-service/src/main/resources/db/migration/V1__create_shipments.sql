CREATE TABLE shipments (
    id UUID PRIMARY KEY,
    tracking_code VARCHAR(40) NOT NULL UNIQUE,
    product_type VARCHAR(100) NOT NULL,
    origin_name VARCHAR(200) NOT NULL,
    destination_name VARCHAR(200) NOT NULL,
    device_id VARCHAR(100),
    min_temperature NUMERIC(6, 2) NOT NULL,
    max_temperature NUMERIC(6, 2) NOT NULL,
    min_humidity NUMERIC(5, 2) NOT NULL,
    max_humidity NUMERIC(5, 2) NOT NULL,
    allowed_violation_seconds BIGINT NOT NULL,
    expected_telemetry_interval_seconds BIGINT NOT NULL,
    low_battery_threshold INTEGER NOT NULL,
    max_route_deviation_meters INTEGER NOT NULL,
    status VARCHAR(30) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_temperature_range CHECK (min_temperature < max_temperature),
    CONSTRAINT chk_humidity_range CHECK (min_humidity < max_humidity),
    CONSTRAINT chk_humidity_bounds CHECK (min_humidity >= 0 AND max_humidity <= 100),
    CONSTRAINT chk_violation_seconds CHECK (allowed_violation_seconds > 0),
    CONSTRAINT chk_telemetry_interval CHECK (expected_telemetry_interval_seconds > 0),
    CONSTRAINT chk_battery_threshold CHECK (low_battery_threshold BETWEEN 1 AND 100),
    CONSTRAINT chk_route_deviation CHECK (max_route_deviation_meters > 0)
);

CREATE UNIQUE INDEX uq_shipments_active_device
    ON shipments (device_id)
    WHERE device_id IS NOT NULL AND status IN ('READY', 'IN_TRANSIT');

CREATE TABLE shipment_route_points (
    shipment_id UUID NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
    sequence_no INTEGER NOT NULL,
    latitude NUMERIC(9, 6) NOT NULL,
    longitude NUMERIC(9, 6) NOT NULL,
    PRIMARY KEY (shipment_id, sequence_no),
    CONSTRAINT chk_route_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT chk_route_longitude CHECK (longitude BETWEEN -180 AND 180)
);

