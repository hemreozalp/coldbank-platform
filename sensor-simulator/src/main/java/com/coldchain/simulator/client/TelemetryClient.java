package com.coldchain.simulator.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class TelemetryClient {

    private final RestClient restClient;

    public TelemetryClient(RestClient telemetryRestClient) {
        this.restClient = telemetryRestClient;
    }

    public void send(TelemetryReading reading, UUID correlationId) {
        restClient.post()
                .uri("/api/v1/telemetry/readings")
                .header("X-Correlation-Id", correlationId.toString())
                .body(reading)
                .retrieve()
                .toBodilessEntity();
    }
}

