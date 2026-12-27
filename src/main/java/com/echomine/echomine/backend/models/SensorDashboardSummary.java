package com.echomine.echomine.backend.models;

import java.time.LocalDateTime;

public record SensorDashboardSummary(long totalReadings, long sensorCount, LocalDateTime lastReadingAt) {
}
