package com.coldchain.monitoring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

@ConfigurationProperties(prefix = "coldbank")
public class MonitoringProperties {

    private URI shipmentServiceUrl = URI.create("http://localhost:8081");

    public URI getShipmentServiceUrl() {
        return shipmentServiceUrl;
    }

    public void setShipmentServiceUrl(URI shipmentServiceUrl) {
        this.shipmentServiceUrl = shipmentServiceUrl;
    }
}

