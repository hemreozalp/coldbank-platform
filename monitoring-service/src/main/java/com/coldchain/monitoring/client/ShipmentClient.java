package com.coldchain.monitoring.client;

import com.coldchain.monitoring.model.MonitoringPolicyState;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ShipmentClient {

    private final RestClient restClient;

    public ShipmentClient(RestClient shipmentRestClient) {
        this.restClient = shipmentRestClient;
    }

    public MonitoringPolicyState getPolicy(UUID shipmentId) {
        ShipmentResponse response = restClient.get()
                .uri("/api/v1/shipments/{id}", shipmentId)
                .retrieve()
                .body(ShipmentResponse.class);
        if (response == null || response.monitoringPolicy() == null) {
            throw new IllegalStateException("Shipment monitoring policy could not be loaded: " + shipmentId);
        }
        return response.toPolicy();
    }
}
