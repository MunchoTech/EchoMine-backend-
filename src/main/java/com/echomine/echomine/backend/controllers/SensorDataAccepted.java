package com.echomine.echomine.backend.controllers;

import java.time.LocalDateTime;
import java.time.Instant;

public record SensorDataAccepted(String message, Long readingId, String sensorId,
                                 LocalDateTime timestamp, Instant receivedAt) {
}
