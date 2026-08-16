package com.coldchain.monitoring.api;

import com.coldchain.monitoring.model.LatestTelemetry;
import com.coldchain.monitoring.store.MonitoringStateStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/monitoring/shipments")
public class MonitoringController {

    private final MonitoringStateStore stateStore;

    public MonitoringController(MonitoringStateStore stateStore) {
        this.stateStore = stateStore;
    }

    @GetMapping("/{id}/latest")
    public ResponseEntity<LatestTelemetry> latest(@PathVariable UUID id) {
        return ResponseEntity.of(stateStore.getLatest(id));
    }
}
