package com.echomine.echomine.backend.controllers;
import com.echomine.echomine.backend.models.SensorData;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensor-data") // All endpoints will be under this URL
public class SensorDataController {

    private static final Logger logger = LoggerFactory.getLogger(SensorDataController.class);

    /**
     * This endpoint receives sensor data from the frontend or simulator.
     * It expects a JSON object matching the SensorData class.
     * Example URL: POST http://localhost:8080/api/sensor-data
     */
    @PostMapping
    public ResponseEntity<SensorDataAccepted> receiveSensorData(@Valid @RequestBody SensorData data) {
        logger.info(
                "Received sensor reading from {}: temperature={} °C, gasLevel={} ppm, vibration={}, pressure={} Pa, timestamp={}",
                data.getSensorId(), data.getTemperature(), data.getGasLevel(), data.getVibration(),
                data.getPressure(), data.getTimestamp());

        // Return success response
        SensorDataAccepted response = new SensorDataAccepted(
                "Sensor data received successfully", data.getSensorId(), data.getTimestamp());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
