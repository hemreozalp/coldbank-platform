package com.coldchain.incident.repository;

import com.coldchain.incident.domain.Incident;
import com.coldchain.incident.domain.IncidentSeverity;
import com.coldchain.incident.domain.IncidentStatus;
import com.coldchain.incident.domain.IncidentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    Optional<Incident> findBySourceEventId(UUID sourceEventId);

    Optional<Incident> findByViolationId(UUID violationId);

    boolean existsByRecoveryEventId(UUID recoveryEventId);

    @Query("""
            select i from Incident i
            where (:shipmentId is null or i.shipmentId = :shipmentId)
              and (:type is null or i.type = :type)
              and (:severity is null or i.severity = :severity)
              and (:status is null or i.status = :status)
            """)
    Page<Incident> search(
            UUID shipmentId,
            IncidentType type,
            IncidentSeverity severity,
            IncidentStatus status,
            Pageable pageable
    );
}
