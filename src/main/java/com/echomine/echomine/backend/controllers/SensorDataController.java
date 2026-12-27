package com.echomine.echomine.backend.controllers;
import com.echomine.echomine.backend.models.SensorData;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensor-data") // All endpoints will be under this URL
public class SensorDataController {

    /**
     * This endpoint receives sensor data from the frontend or simulator.
     * It expects a JSON object matching the SensorData class.
     * Example URL: POST http://localhost:8080/api/sensor-data
     */
    @PostMapping
    public ResponseEntity<String> receiveSensorData(@Valid @RequestBody SensorData data) {
        // Log the received data to the console
        System.out.println("Received Sensor Data:");
        System.out.println("Sensor ID: " + data.getSensorId());
        System.out.println("Temperature: " + data.getTemperature());
        System.out.println("Gas Level: " + data.getGasLevel());
        System.out.println("Vibration: " + data.getVibration());
        System.out.println("Pressure: " + data.getPressure());
        System.out.println("Timestamp: " + data.getTimestamp());

        // Return success response
        return new ResponseEntity<>("Sensor data received successfully", HttpStatus.OK);
    }
}
