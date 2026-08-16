package com.coldchain.incident.event;

import com.coldchain.incident.service.IncidentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class ViolationKafkaListener {

    private final ObjectMapper objectMapper;
    private final IncidentService incidentService;

    public ViolationKafkaListener(ObjectMapper objectMapper, IncidentService incidentService) {
        this.objectMapper = objectMapper;
        this.incidentService = incidentService;
    }

    @KafkaListener(topics = "coldchain.monitoring.violations.v1", groupId = "incident-violations-v1")
    public void onViolation(String json) {
        MonitoringViolationEvent event = objectMapper.readValue(json, MonitoringViolationEvent.class);
        try {
            MDC.put("eventId", event.eventId().toString());
            MDC.put("correlationId", event.correlationId().toString());
            MDC.put("shipmentId", event.payload().shipmentId().toString());
            incidentService.process(event);
        } finally {
            MDC.remove("eventId");
            MDC.remove("correlationId");
            MDC.remove("shipmentId");
        }
    }
}
