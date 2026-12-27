package com.echomine.echomine.backend.controllers;

import com.echomine.echomine.backend.models.SensorReadingEntity;
import java.time.Instant;
import java.time.LocalDateTime;

public record SensorReadingView(Long id, String sensorId, Double temperature, Double gasLevel,
                                Double vibration, Double pressure, LocalDateTime timestamp,
                                Instant receivedAt) {

    public static SensorReadingView from(SensorReadingEntity reading) {
        return new SensorReadingView(reading.getId(), reading.getSensorId(), reading.getTemperature(),
                reading.getGasLevel(), reading.getVibration(), reading.getPressure(), reading.getTimestamp(),
                reading.getReceivedAt());
    }
}
