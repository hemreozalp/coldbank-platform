package com.coldchain.shipment.repository;

import com.coldchain.shipment.domain.Shipment;
import com.coldchain.shipment.domain.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {
    boolean existsByTrackingCode(String trackingCode);

    boolean existsByDeviceIdAndStatusInAndIdNot(
            String deviceId,
            Collection<ShipmentStatus> statuses,
            UUID excludedId
    );

    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);

    Page<Shipment> findByDeviceId(String deviceId, Pageable pageable);

    Page<Shipment> findByStatusAndDeviceId(ShipmentStatus status, String deviceId, Pageable pageable);
}

