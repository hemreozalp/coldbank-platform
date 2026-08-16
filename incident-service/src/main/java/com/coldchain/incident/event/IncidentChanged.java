package com.coldchain.incident.event;

import com.coldchain.incident.domain.Incident;

import java.util.UUID;

public record IncidentChanged(String type, Incident incident, UUID correlationId) {
}
