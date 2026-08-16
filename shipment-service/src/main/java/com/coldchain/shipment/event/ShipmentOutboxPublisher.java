package com.coldchain.shipment.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class ShipmentOutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentOutboxPublisher.class);

    private final JdbcTemplate jdbcTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionTemplate transactionTemplate;

    public ShipmentOutboxPublisher(
            JdbcTemplate jdbcTemplate,
            KafkaTemplate<String, String> kafkaTemplate,
            TransactionTemplate transactionTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.transactionTemplate = transactionTemplate;
    }

    @Scheduled(fixedDelayString = "${coldbank.outbox.fixed-delay:1000}")
    public void publishBatch() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                List<OutboxRow> rows = jdbcTemplate.query("""
                                SELECT event_id, topic, event_key, payload::text
                                FROM outbox_events
                                WHERE published_at IS NULL
                                ORDER BY created_at
                                LIMIT 100
                                FOR UPDATE SKIP LOCKED
                                """,
                        (resultSet, rowNumber) -> new OutboxRow(
                                resultSet.getObject("event_id", UUID.class),
                                resultSet.getString("topic"), resultSet.getString("event_key"),
                                resultSet.getString("payload")));
                for (OutboxRow row : rows) {
                    kafkaTemplate.send(row.topic(), row.key(), row.payload()).join();
                    jdbcTemplate.update(
                            "UPDATE outbox_events SET published_at = ? WHERE event_id = ?",
                            Timestamp.from(Instant.now()), row.eventId());
                }
            });
        } catch (RuntimeException exception) {
            log.warn("Shipment outbox publish will be retried", exception);
        }
    }

    private record OutboxRow(UUID eventId, String topic, String key, String payload) {
    }
}
