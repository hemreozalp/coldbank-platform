package com.coldchain.monitoring.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;

@Configuration
public class MonitoringConfiguration {

    @Bean
    RestClient shipmentRestClient(MonitoringProperties properties) {
        return RestClient.builder().baseUrl(properties.getShipmentServiceUrl().toString()).build();
    }

    @Bean
    NewTopic monitoringViolationsTopic() {
        return TopicBuilder.name("coldchain.monitoring.violations.v1")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic monitoringTelemetryDlt() {
        return TopicBuilder.name("coldchain.telemetry.readings.v1.dlt").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic monitoringShipmentDlt() {
        return TopicBuilder.name("coldchain.shipment.lifecycle.v1.dlt").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, exception) -> new TopicPartition(record.topic() + ".dlt", record.partition()));
        ExponentialBackOff backOff = new ExponentialBackOff(1_000, 5.0);
        backOff.setMaxInterval(15_000);
        backOff.setMaxElapsedTime(21_000);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);
        handler.addNotRetryableExceptions(JacksonException.class);
        return handler;
    }
}
