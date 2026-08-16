package com.coldchain.simulator.domain;

public enum SimulationScenario {
    NORMAL,
    TEMPERATURE_VIOLATION,
    HUMIDITY_VIOLATION,
    SENSOR_OFFLINE,
    LOW_BATTERY,
    DOOR_OPENED,
    ROUTE_DEVIATION,
    DUPLICATE_EVENTS,
    OUT_OF_ORDER_EVENTS
}
