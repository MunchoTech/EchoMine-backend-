package com.echomine.echomine.backend.models;
import java.time.LocalDateTime;

/**
 * This class represents a single sensor data reading.
 * It will be sent from the microcontrollers to the backend as JSON.
 */
public class SensorData {

    // 🔸 Temperature in Celsius
    private double temperature;

    // 🔸 Gas concentration in parts per million (ppm)
    private double gasLevel;

    // 🔸 Vibration intensity (could be in Hz or g-force)
    private double vibration;

    // 🔸 Air pressure in Pascals (Pa)
    private double pressure;

    // 🔸 Timestamp of when the reading was taken
    private LocalDateTime timestamp;

    // 🧱 Empty constructor (needed for Spring to deserialize JSON)
    public SensorData() {}

    // 🧱 Full constructor
    public SensorData(double temperature, double gasLevel, double vibration, double pressure, LocalDateTime timestamp) {
        this.temperature = temperature;
        this.gasLevel = gasLevel;
        this.vibration = vibration;
        this.pressure = pressure;
        this.timestamp = timestamp;
    }

    // ✅ Getters and setters for all fields
    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getGasLevel() {
        return gasLevel;
    }

    public void setGasLevel(double gasLevel) {
        this.gasLevel = gasLevel;
    }

    public double getVibration() {
        return vibration;
    }

    public void setVibration(double vibration) {
        this.vibration = vibration;
    }

    public double getPressure() {
        return pressure;
    }

    public void setPressure(double pressure) {
        this.pressure = pressure;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}