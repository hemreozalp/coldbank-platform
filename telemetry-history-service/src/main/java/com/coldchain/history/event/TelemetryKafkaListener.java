package com.coldchain.history.event;

import com.coldchain.history.service.TelemetryHistoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class TelemetryKafkaListener {

    private final ObjectMapper objectMapper;
    private final TelemetryHistoryService historyService;

    public TelemetryKafkaListener(ObjectMapper objectMapper, TelemetryHistoryService historyService) {
        this.objectMapper = objectMapper;
        this.historyService = historyService;
    }

    @KafkaListener(topics = "coldchain.telemetry.readings.v1", groupId = "telemetry-history-v1")
    public void onTelemetry(String json) {
        TelemetryReceivedEvent event = objectMapper.readValue(json, TelemetryReceivedEvent.class);
        try {
            MDC.put("eventId", event.eventId().toString());
            MDC.put("correlationId", event.correlationId().toString());
            MDC.put("shipmentId", event.payload().shipmentId().toString());
            historyService.store(event);
        } finally {
            MDC.remove("eventId");
            MDC.remove("correlationId");
            MDC.remove("shipmentId");
        }
    }
}
