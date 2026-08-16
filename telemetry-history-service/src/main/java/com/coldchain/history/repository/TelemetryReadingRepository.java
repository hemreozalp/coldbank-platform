package com.coldchain.history.repository;

import com.coldchain.history.domain.TelemetryReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TelemetryReadingRepository extends JpaRepository<TelemetryReading, UUID> {

    Page<TelemetryReading> findByShipmentIdAndRecordedAtBetweenOrderByRecordedAtAsc(
            UUID shipmentId, Instant from, Instant to, Pageable pageable);

    @Query("""
            select count(r), min(r.recordedAt), max(r.recordedAt),
                   min(r.temperature), max(r.temperature), avg(r.temperature),
                   min(r.humidity), max(r.humidity), avg(r.humidity)
            from TelemetryReading r
            where r.shipmentId = :shipmentId
              and r.recordedAt between :from and :to
            """)
    List<Object[]> summarize(UUID shipmentId, Instant from, Instant to);
}
