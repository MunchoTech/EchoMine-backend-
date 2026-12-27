package com.echomine.echomine.backend.controllers;

import java.time.LocalDateTime;

public record SensorDataAccepted(String message, String sensorId, LocalDateTime timestamp) {
}
