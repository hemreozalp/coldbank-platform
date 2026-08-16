package com.coldchain.simulator.api;

import com.coldchain.simulator.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/simulations")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping
    ResponseEntity<SimulationResponse> start(@Valid @RequestBody StartSimulationRequest request) {
        return ResponseEntity.accepted().body(simulationService.start(request));
    }

    @GetMapping("/{id}")
    SimulationResponse get(@PathVariable UUID id) {
        return simulationService.get(id);
    }

    @DeleteMapping("/{id}")
    SimulationResponse stop(@PathVariable UUID id) {
        return simulationService.stop(id);
    }
}

