package com.coldchain.incident.api;

import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;
import com.coldchain.incident.service.IncidentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping("/incidents")
    public Page<IncidentResponse> list(
            @RequestParam(required = false) UUID shipmentId,
            @RequestParam(required = false) IncidentType type,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(required = false) IncidentStatus status,
            @PageableDefault(size = 50, sort = "detectedAt") Pageable pageable
    ) {
        return service.search(shipmentId, type, severity, status, pageable);
    }

    @GetMapping("/incidents/{id}")
    public IncidentResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @GetMapping("/shipments/{shipmentId}/incidents")
    public Page<IncidentResponse> byShipment(
            @PathVariable UUID shipmentId,
            @RequestParam(required = false) IncidentType type,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(required = false) IncidentStatus status,
            @PageableDefault(size = 50, sort = "detectedAt") Pageable pageable
    ) {
        return service.search(shipmentId, type, severity, status, pageable);
    }

    @PostMapping("/incidents/{id}/acknowledge")
    public IncidentResponse acknowledge(@PathVariable UUID id) {
        return service.acknowledge(id);
    }

    @PostMapping("/incidents/{id}/resolve")
    public IncidentResponse resolve(@PathVariable UUID id) {
        return service.resolve(id);
    }
}
