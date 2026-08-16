package com.coldchain.monitoring.store;

import com.coldchain.monitoring.model.LatestTelemetry;
import com.coldchain.monitoring.model.MonitoringPolicyState;
import com.coldchain.monitoring.model.ViolationState;
import com.coldchain.monitoring.model.ViolationType;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MonitoringStateStore {

    private static final String HEARTBEAT_KEY = "device:heartbeat:due";
    private static final Duration READING_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public MonitoringStateStore(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public boolean claimReading(UUID readingId) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                "processed-reading:" + readingId, "1", READING_TTL));
    }

    public void releaseReading(UUID readingId) {
        redis.delete("processed-reading:" + readingId);
    }

    public Optional<MonitoringPolicyState> getPolicy(UUID shipmentId) {
        return read(policyKey(shipmentId), MonitoringPolicyState.class);
    }

    public void savePolicy(MonitoringPolicyState policy) {
        write(policyKey(policy.shipmentId()), policy);
    }

    public Optional<LatestTelemetry> getLatest(UUID shipmentId) {
        return read(latestKey(shipmentId), LatestTelemetry.class);
    }

    public void saveLatest(LatestTelemetry telemetry) {
        write(latestKey(telemetry.shipmentId()), telemetry);
    }

    public Optional<ViolationState> getViolation(UUID shipmentId, ViolationType type) {
        return read(violationKey(shipmentId, type), ViolationState.class);
    }

    public void saveViolation(UUID shipmentId, ViolationType type, ViolationState state) {
        write(violationKey(shipmentId, type), state);
    }

    public void deleteViolation(UUID shipmentId, ViolationType type) {
        redis.delete(violationKey(shipmentId, type));
    }

    public void scheduleHeartbeat(UUID shipmentId, String deviceId, Instant dueAt) {
        redis.opsForZSet().add(HEARTBEAT_KEY, heartbeatMember(shipmentId, deviceId), dueAt.toEpochMilli());
    }

    public List<HeartbeatDue> dueHeartbeats(Instant now, int limit) {
        var members = redis.opsForZSet().rangeByScore(HEARTBEAT_KEY, 0, now.toEpochMilli(), 0, limit);
        if (members == null) {
            return List.of();
        }
        return members.stream().map(this::parseHeartbeat).toList();
    }

    public void removeHeartbeat(UUID shipmentId, String deviceId) {
        redis.opsForZSet().remove(HEARTBEAT_KEY, heartbeatMember(shipmentId, deviceId));
    }

    private <T> Optional<T> read(String key, Class<T> type) {
        String json = redis.opsForValue().get(key);
        return json == null ? Optional.empty() : Optional.of(objectMapper.readValue(json, type));
    }

    private void write(String key, Object value) {
        redis.opsForValue().set(key, objectMapper.writeValueAsString(value));
    }

    private HeartbeatDue parseHeartbeat(String member) {
        String[] values = member.split("\\|", 2);
        return new HeartbeatDue(UUID.fromString(values[0]), values[1]);
    }

    private String heartbeatMember(UUID shipmentId, String deviceId) {
        return shipmentId + "|" + deviceId;
    }

    private String policyKey(UUID shipmentId) {
        return "shipment:" + shipmentId + ":policy";
    }

    private String latestKey(UUID shipmentId) {
        return "shipment:" + shipmentId + ":latest";
    }

    private String violationKey(UUID shipmentId, ViolationType type) {
        return "shipment:" + shipmentId + ":violation:" + type.name();
    }

    public record HeartbeatDue(UUID shipmentId, String deviceId) {
    }
}
