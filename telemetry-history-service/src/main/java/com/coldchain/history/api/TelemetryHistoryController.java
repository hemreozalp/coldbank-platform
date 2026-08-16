package com.coldchain.history.api;

import com.coldchain.history.service.TelemetryHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/telemetry-history/shipments/{shipmentId}")
public class TelemetryHistoryController {

    private final TelemetryHistoryService service;

    public TelemetryHistoryController(TelemetryHistoryService service) {
        this.service = service;
    }

    @GetMapping("/readings")
    public Page<TelemetryReadingResponse> readings(
            @PathVariable UUID shipmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        return service.readings(shipmentId, from, to, page, size);
    }

    @GetMapping("/summary")
    public TelemetrySummaryResponse summary(
            @PathVariable UUID shipmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return service.summary(shipmentId, from, to);
    }
}
