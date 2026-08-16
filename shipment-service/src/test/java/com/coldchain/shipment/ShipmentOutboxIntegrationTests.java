package com.coldchain.shipment;

import com.coldchain.shipment.api.CreateShipmentRequest;
import com.coldchain.shipment.api.MonitoringPolicyRequest;
import com.coldchain.shipment.api.RoutePointRequest;
import com.coldchain.shipment.service.ShipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "coldbank.outbox.fixed-delay=60000")
class ShipmentOutboxIntegrationTests {

    @Autowired
    ShipmentService shipmentService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void databaseCommitCreatesOutboxEventAtomically() {
        shipmentService.create(request("OUTBOX-1001"));

        Integer shipments = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM shipments WHERE tracking_code = 'OUTBOX-1001'", Integer.class);
        Integer outboxEvents = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM outbox_events WHERE published_at IS NULL", Integer.class);

        assertThat(shipments).isEqualTo(1);
        assertThat(outboxEvents).isGreaterThanOrEqualTo(1);
    }

    private CreateShipmentRequest request(String trackingCode) {
        MonitoringPolicyRequest policy = new MonitoringPolicyRequest(
                new BigDecimal("2"), new BigDecimal("8"),
                new BigDecimal("30"), new BigDecimal("70"),
                60, 10, 20, 500,
                List.of(
                        new RoutePointRequest(new BigDecimal("41.0082"), new BigDecimal("28.9784")),
                        new RoutePointRequest(new BigDecimal("39.9334"), new BigDecimal("32.8597"))
                )
        );
        return new CreateShipmentRequest(
                trackingCode, "VACCINE", "Istanbul", "Ankara", policy);
    }
}
