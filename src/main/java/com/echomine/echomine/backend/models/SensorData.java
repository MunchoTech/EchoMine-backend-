package com.echomine.echomine.backend.models;
import java.time.LocalDateTime;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * This class represents a single sensor data reading.
 * It will be sent from the microcontrollers to the backend as JSON.
 */
public class SensorData {

    @NotBlank(message = "sensorId is required")
    @Size(max = 64, message = "sensorId must be at most 64 characters")
    private String sensorId;

    // 🔸 Temperature in Celsius
    @NotNull
    @DecimalMin(value = "-80.0", message = "temperature must be at least -80 °C")
    @DecimalMax(value = "150.0", message = "temperature must not exceed 150 °C")
    private Double temperature;

    // 🔸 Gas concentration in parts per million (ppm)
    @NotNull
    @DecimalMin(value = "0.0", message = "gasLevel must be zero or greater")
    private Double gasLevel;

    // 🔸 Vibration intensity (could be in Hz or g-force)
    @NotNull
    @DecimalMin(value = "0.0", message = "vibration must be zero or greater")
    private Double vibration;

    // 🔸 Air pressure in Pascals (Pa)
    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "pressure must be greater than zero")
    private Double pressure;

    // 🔸 Timestamp of when the reading was taken
    @NotNull
    private LocalDateTime timestamp;

    // 🧱 Empty constructor (needed for Spring to deserialize JSON)
    public SensorData() {}

    // 🧱 Full constructor
    public SensorData(Double temperature, Double gasLevel, Double vibration, Double pressure, LocalDateTime timestamp) {
        this.temperature = temperature;
        this.gasLevel = gasLevel;
        this.vibration = vibration;
        this.pressure = pressure;
        this.timestamp = timestamp;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    // ✅ Getters and setters for all fields
    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getGasLevel() {
        return gasLevel;
    }

    public void setGasLevel(Double gasLevel) {
        this.gasLevel = gasLevel;
    }

    public Double getVibration() {
        return vibration;
    }

    public void setVibration(Double vibration) {
        this.vibration = vibration;
    }

    public Double getPressure() {
        return pressure;
    }

    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
