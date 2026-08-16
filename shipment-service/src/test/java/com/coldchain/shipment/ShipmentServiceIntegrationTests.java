package com.coldchain.shipment;

import com.coldchain.shipment.api.CreateShipmentRequest;
import com.coldchain.shipment.api.MonitoringPolicyRequest;
import com.coldchain.shipment.api.RoutePointRequest;
import com.coldchain.shipment.domain.ShipmentStatus;
import com.coldchain.shipment.error.ConflictException;
import com.coldchain.shipment.event.ShipmentEventType;
import com.coldchain.shipment.service.ShipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ShipmentServiceIntegrationTests {

    @Autowired
    private ShipmentService shipmentService;

    @Test
    void createsAndCompletesShipmentLifecycle() {
        var created = shipmentService.create(request("CC-1001"));

        assertThat(created.status()).isEqualTo(ShipmentStatus.CREATED);

        var ready = shipmentService.assignDevice(created.id(), "SENSOR-1001");
        assertThat(ready.status()).isEqualTo(ShipmentStatus.READY);

        var inTransit = shipmentService.transition(created.id(), ShipmentEventType.SHIPMENT_STARTED);
        assertThat(inTransit.status()).isEqualTo(ShipmentStatus.IN_TRANSIT);

        var delivered = shipmentService.transition(created.id(), ShipmentEventType.SHIPMENT_DELIVERED);
        assertThat(delivered.status()).isEqualTo(ShipmentStatus.DELIVERED);
    }

    @Test
    void rejectsInvalidLifecycleTransition() {
        var created = shipmentService.create(request("CC-1002"));

        assertThatThrownBy(() -> shipmentService.transition(created.id(), ShipmentEventType.SHIPMENT_STARTED))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void preventsDeviceFromBeingAssignedToTwoActiveShipments() {
        var first = shipmentService.create(request("CC-1003"));
        var second = shipmentService.create(request("CC-1004"));
        shipmentService.assignDevice(first.id(), "SENSOR-SHARED");

        assertThatThrownBy(() -> shipmentService.assignDevice(second.id(), "SENSOR-SHARED"))
                .isInstanceOf(ConflictException.class);
    }

    private CreateShipmentRequest request(String trackingCode) {
        var policy = new MonitoringPolicyRequest(
                new BigDecimal("2.0"),
                new BigDecimal("8.0"),
                BigDecimal.ZERO,
                new BigDecimal("70.0"),
                300,
                30,
                20,
                500,
                List.of(
                        new RoutePointRequest(new BigDecimal("41.015137"), new BigDecimal("28.979530")),
                        new RoutePointRequest(new BigDecimal("39.933365"), new BigDecimal("32.859741"))
                )
        );
        return new CreateShipmentRequest(
                trackingCode,
                "VACCINE",
                "Istanbul Warehouse",
                "Ankara Hospital",
                policy
        );
    }
}

