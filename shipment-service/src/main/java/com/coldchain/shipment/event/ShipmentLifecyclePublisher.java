package com.coldchain.shipment.event;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

import java.sql.Timestamp;

@Component
public class ShipmentLifecyclePublisher {

    private static final String TOPIC = "coldchain.shipment.lifecycle.v1";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public ShipmentLifecyclePublisher(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void publish(ShipmentChanged changed) {
        ShipmentLifecycleEvent event = ShipmentLifecycleEvent.from(changed);
        jdbcTemplate.update("""
                        INSERT INTO outbox_events
                            (event_id, aggregate_id, topic, event_key, payload, created_at)
                        VALUES (?, ?, ?, ?, CAST(? AS jsonb), ?)
                        """,
                event.eventId(), event.payload().shipmentId(), TOPIC,
                event.payload().shipmentId().toString(), objectMapper.writeValueAsString(event),
                Timestamp.from(event.occurredAt()));
    }
}
