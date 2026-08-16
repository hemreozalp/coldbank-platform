package com.coldchain.monitoring.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.coldchain.monitoring.metrics.MonitoringMetrics;
import tools.jackson.databind.ObjectMapper;

@Component
public class ViolationPublisher {

    public static final String TOPIC = "coldchain.monitoring.violations.v1";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final MonitoringMetrics metrics;
    private final ObjectMapper objectMapper;

    public ViolationPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            MonitoringMetrics metrics,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    public void publish(MonitoringViolationEvent event) {
        kafkaTemplate.send(TOPIC, event.payload().shipmentId().toString(),
                objectMapper.writeValueAsString(event)).join();
        if ("ViolationDetected".equals(event.eventType())) {
            metrics.violation();
        }
    }
}
