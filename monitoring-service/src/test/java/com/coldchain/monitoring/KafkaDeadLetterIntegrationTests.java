package com.coldchain.monitoring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class KafkaDeadLetterIntegrationTests {

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    ConsumerFactory<String, String> consumerFactory;

    @Test
    void malformedMessageMovesToDltWithoutBlockingConsumer() {
        try (var consumer = consumerFactory.createConsumer(
                "dlt-test-" + UUID.randomUUID(), "dlt-test-client")) {
            consumer.subscribe(List.of("coldchain.telemetry.readings.v1.dlt"));
            kafkaTemplate.send(
                    "coldchain.telemetry.readings.v1", UUID.randomUUID().toString(), "not-json").get();

            boolean received = false;
            long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
            while (!received && System.nanoTime() < deadline) {
                received = !consumer.poll(Duration.ofMillis(250)).isEmpty();
            }
            assertThat(received).isTrue();
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }
}
