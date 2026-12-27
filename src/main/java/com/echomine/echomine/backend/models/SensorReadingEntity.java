package com.echomine.echomine.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings", indexes = {
        @Index(name = "idx_sensor_readings_sensor_time", columnList = "sensor_id, reading_time")
})
public class SensorReadingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false, length = 64)
    private String sensorId;

    @Column(nullable = false)
    private Double temperature;

    @Column(name = "gas_level", nullable = false)
    private Double gasLevel;

    @Column(nullable = false)
    private Double vibration;

    @Column(nullable = false)
    private Double pressure;

    @Column(name = "reading_time", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected SensorReadingEntity() {
    }

    public SensorReadingEntity(String sensorId, Double temperature, Double gasLevel, Double vibration,
                               Double pressure, LocalDateTime timestamp, Instant receivedAt) {
        this.sensorId = sensorId;
        this.temperature = temperature;
        this.gasLevel = gasLevel;
        this.vibration = vibration;
        this.pressure = pressure;
        this.timestamp = timestamp;
        this.receivedAt = receivedAt;
    }

    public Long getId() { return id; }
    public String getSensorId() { return sensorId; }
    public Double getTemperature() { return temperature; }
    public Double getGasLevel() { return gasLevel; }
    public Double getVibration() { return vibration; }
    public Double getPressure() { return pressure; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Instant getReceivedAt() { return receivedAt; }
}
