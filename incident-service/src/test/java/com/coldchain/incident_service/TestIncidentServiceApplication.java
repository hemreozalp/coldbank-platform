package com.coldchain.incident_service;

import org.springframework.boot.SpringApplication;

public class TestIncidentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(IncidentServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
