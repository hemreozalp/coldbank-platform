package com.coldchain.telemetry.event;

import com.coldchain.telemetry.error.KafkaPublishException;
import com.coldchain.telemetry.metrics.TelemetryMetrics;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.concurrent.CompletionException;

@Component
public class TelemetryPublisher {

    private static final String TOPIC = "coldchain.telemetry.readings.v1";
    private static final Duration PUBLISH_TIMEOUT = Duration.ofSeconds(5);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TelemetryMetrics metrics;
    private final ObjectMapper objectMapper;

    public TelemetryPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            TelemetryMetrics metrics,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    public void publish(TelemetryReceivedEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.payload().shipmentId().toString(),
                            objectMapper.writeValueAsString(event))
                    .orTimeout(PUBLISH_TIMEOUT.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
                    .join();
            metrics.accepted();
        } catch (CompletionException exception) {
            metrics.rejected();
            throw new KafkaPublishException("Telemetry could not be accepted by Kafka", exception.getCause());
        }
    }
}
