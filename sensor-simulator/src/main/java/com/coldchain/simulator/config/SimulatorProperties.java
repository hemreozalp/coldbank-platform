package com.coldchain.simulator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

@ConfigurationProperties(prefix = "coldbank")
public class SimulatorProperties {

    private URI telemetryIngestionUrl = URI.create("http://localhost:8082");

    public URI getTelemetryIngestionUrl() {
        return telemetryIngestionUrl;
    }

    public void setTelemetryIngestionUrl(URI telemetryIngestionUrl) {
        this.telemetryIngestionUrl = telemetryIngestionUrl;
    }
}

