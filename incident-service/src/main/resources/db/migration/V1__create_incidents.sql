CREATE TABLE incidents (
    id UUID PRIMARY KEY,
    violation_id UUID NOT NULL UNIQUE,
    shipment_id UUID NOT NULL,
    device_id VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    source_event_id UUID NOT NULL UNIQUE,
    recovery_event_id UUID UNIQUE,
    observed_value NUMERIC(12, 4),
    minimum_allowed NUMERIC(12, 4),
    maximum_allowed NUMERIC(12, 4),
    started_at TIMESTAMPTZ NOT NULL,
    detected_at TIMESTAMPTZ NOT NULL,
    recovered_at TIMESTAMPTZ,
    acknowledged_at TIMESTAMPTZ,
    resolved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_incident_status CHECK (status IN ('OPEN', 'ACKNOWLEDGED', 'RESOLVED'))
);

CREATE INDEX idx_incidents_shipment ON incidents (shipment_id, detected_at DESC);
CREATE INDEX idx_incidents_filters ON incidents (status, type, severity);
