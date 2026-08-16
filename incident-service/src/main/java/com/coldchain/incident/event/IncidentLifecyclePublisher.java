package com.coldchain.incident.event;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

import java.sql.Timestamp;

@Component
public class IncidentLifecyclePublisher {

    private static final String TOPIC = "coldchain.incident.lifecycle.v1";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public IncidentLifecyclePublisher(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void publish(IncidentChanged changed) {
        IncidentLifecycleEvent event = IncidentLifecycleEvent.from(changed);
        jdbcTemplate.update("""
                        INSERT INTO outbox_events
                            (event_id, aggregate_id, topic, event_key, payload, created_at)
                        VALUES (?, ?, ?, ?, CAST(? AS jsonb), ?)
                        """,
                event.eventId(), event.payload().incidentId(), TOPIC,
                event.payload().shipmentId().toString(), objectMapper.writeValueAsString(event),
                Timestamp.from(event.occurredAt()));
    }
}
