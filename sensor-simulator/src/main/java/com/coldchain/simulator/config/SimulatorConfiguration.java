package com.coldchain.simulator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class SimulatorConfiguration {

    @Bean
    RestClient telemetryRestClient(SimulatorProperties properties) {
        return RestClient.builder().baseUrl(properties.getTelemetryIngestionUrl().toString()).build();
    }

    @Bean(destroyMethod = "shutdown")
    ScheduledExecutorService simulationExecutor() {
        return Executors.newScheduledThreadPool(4, Thread.ofPlatform().name("sensor-simulation-", 0).factory());
    }
}
