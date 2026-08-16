package com.coldchain.monitoring.event;

import com.coldchain.monitoring.service.MonitoringProcessor;
import org.springframework.kafka.annotation.KafkaListener;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class MonitoringKafkaListeners {

    private final ObjectMapper objectMapper;
    private final MonitoringProcessor processor;

    public MonitoringKafkaListeners(ObjectMapper objectMapper, MonitoringProcessor processor) {
        this.objectMapper = objectMapper;
        this.processor = processor;
    }

    @KafkaListener(topics = "coldchain.shipment.lifecycle.v1", groupId = "monitoring-shipment-v1")
    public void onShipmentLifecycle(String json) {
        ShipmentLifecycleEvent event = objectMapper.readValue(json, ShipmentLifecycleEvent.class);
        withContext(event.eventId(), event.correlationId(), event.payload().shipmentId(),
                () -> processor.processShipment(event));
    }

    @KafkaListener(topics = "coldchain.telemetry.readings.v1", groupId = "monitoring-telemetry-v1")
    public void onTelemetry(String json) {
        TelemetryReceivedEvent event = objectMapper.readValue(json, TelemetryReceivedEvent.class);
        withContext(event.eventId(), event.correlationId(), event.payload().shipmentId(),
                () -> processor.processTelemetry(event));
    }

    private void withContext(
            java.util.UUID eventId, java.util.UUID correlationId,
            java.util.UUID shipmentId, Runnable action
    ) {
        try {
            MDC.put("eventId", eventId.toString());
            MDC.put("correlationId", correlationId.toString());
            MDC.put("shipmentId", shipmentId.toString());
            action.run();
        } finally {
            MDC.remove("eventId");
            MDC.remove("correlationId");
            MDC.remove("shipmentId");
        }
    }
}
