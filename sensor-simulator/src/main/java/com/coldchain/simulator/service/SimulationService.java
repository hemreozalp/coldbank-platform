package com.coldchain.simulator.service;

import com.coldchain.simulator.api.SimulationResponse;
import com.coldchain.simulator.api.StartSimulationRequest;
import com.coldchain.simulator.client.TelemetryClient;
import com.coldchain.simulator.domain.SimulationScenario;
import com.coldchain.simulator.domain.SimulationStatus;
import com.coldchain.simulator.error.SimulationNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SimulationService {

    private static final Logger log = LoggerFactory.getLogger(SimulationService.class);
    private static final int MAX_ACTIVE_SIMULATIONS = 100;

    private final ScheduledExecutorService executor;
    private final TelemetryScenarioGenerator generator;
    private final TelemetryClient telemetryClient;
    private final ConcurrentMap<UUID, SimulationExecution> simulations = new ConcurrentHashMap<>();

    public SimulationService(ScheduledExecutorService executor,
                             TelemetryScenarioGenerator generator,
                             TelemetryClient telemetryClient) {
        this.executor = executor;
        this.generator = generator;
        this.telemetryClient = telemetryClient;
    }

    public SimulationResponse start(StartSimulationRequest request) {
        long activeCount = simulations.values().stream().filter(SimulationExecution::isRunning).count();
        if (activeCount >= MAX_ACTIVE_SIMULATIONS) {
            throw new IllegalStateException("Maximum active simulation count has been reached");
        }

        UUID id = UUID.randomUUID();
        Instant startedAt = Instant.now();
        long totalReadings = Math.max(1,
                TimeUnit.SECONDS.toMillis(request.durationSeconds()) / request.intervalMillis());
        SimulationExecution execution = new SimulationExecution(
                id,
                request,
                startedAt,
                startedAt.plus(request.durationSeconds(), ChronoUnit.SECONDS),
                totalReadings
        );
        simulations.put(id, execution);
        ScheduledFuture<?> future = executor.scheduleAtFixedRate(
                () -> tick(execution),
                0,
                request.intervalMillis(),
                TimeUnit.MILLISECONDS
        );
        execution.setFuture(future);
        return execution.response();
    }

    public SimulationResponse get(UUID id) {
        return find(id).response();
    }

    public SimulationResponse stop(UUID id) {
        SimulationExecution execution = find(id);
        execution.stop();
        return execution.response();
    }

    private void tick(SimulationExecution execution) {
        if (!execution.isRunning()) {
            return;
        }
        long index = execution.nextIndex();
        if (index >= execution.totalReadings()) {
            execution.complete();
            return;
        }

        if (execution.request().scenario() == SimulationScenario.SENSOR_OFFLINE
                && index >= Math.max(1, execution.totalReadings() / 4)) {
            return;
        }

        try {
            Instant recordedAt = Instant.now();
            if (execution.request().scenario() == SimulationScenario.OUT_OF_ORDER_EVENTS
                    && index > 0 && index % 3 == 2) {
                recordedAt = recordedAt.minusMillis(execution.request().intervalMillis() * 3);
            }
            var reading = generator.generate(
                    execution.request(),
                    index,
                    execution.totalReadings(),
                    recordedAt
            );
            telemetryClient.send(reading, execution.id());
            execution.markEmitted();
            if (execution.request().scenario() == SimulationScenario.DUPLICATE_EVENTS) {
                telemetryClient.send(reading, execution.id());
                execution.markEmitted();
            }
        } catch (RuntimeException exception) {
            log.error("Simulation failed simulationId={} shipmentId={}",
                    execution.id(), execution.request().shipmentId(), exception);
            execution.fail(exception.getMessage());
        }
    }

    private SimulationExecution find(UUID id) {
        SimulationExecution execution = simulations.get(id);
        if (execution == null) {
            throw new SimulationNotFoundException("Simulation not found: " + id);
        }
        return execution;
    }

    private static final class SimulationExecution {
        private final UUID id;
        private final StartSimulationRequest request;
        private final Instant startedAt;
        private final Instant expectedEndAt;
        private final long totalReadings;
        private final AtomicLong index = new AtomicLong();
        private final AtomicLong emittedReadings = new AtomicLong();
        private volatile SimulationStatus status = SimulationStatus.RUNNING;
        private volatile String failureReason;
        private volatile ScheduledFuture<?> future;

        private SimulationExecution(UUID id, StartSimulationRequest request, Instant startedAt,
                                    Instant expectedEndAt, long totalReadings) {
            this.id = id;
            this.request = request;
            this.startedAt = startedAt;
            this.expectedEndAt = expectedEndAt;
            this.totalReadings = totalReadings;
        }

        UUID id() { return id; }
        StartSimulationRequest request() { return request; }
        long totalReadings() { return totalReadings; }
        long nextIndex() { return index.getAndIncrement(); }
        boolean isRunning() { return status == SimulationStatus.RUNNING; }
        void markEmitted() { emittedReadings.incrementAndGet(); }
        void setFuture(ScheduledFuture<?> future) {
            this.future = future;
            if (!isRunning()) {
                future.cancel(false);
            }
        }

        void complete() {
            status = SimulationStatus.COMPLETED;
            cancelFuture();
        }

        void stop() {
            if (isRunning()) {
                status = SimulationStatus.STOPPED;
                cancelFuture();
            }
        }

        void fail(String reason) {
            failureReason = reason;
            status = SimulationStatus.FAILED;
            cancelFuture();
        }

        private void cancelFuture() {
            ScheduledFuture<?> current = future;
            if (current != null) {
                current.cancel(false);
            }
        }

        SimulationResponse response() {
            return new SimulationResponse(
                    id,
                    request.shipmentId(),
                    request.deviceId(),
                    request.scenario(),
                    status,
                    emittedReadings.get(),
                    startedAt,
                    expectedEndAt,
                    failureReason
            );
        }
    }
}
