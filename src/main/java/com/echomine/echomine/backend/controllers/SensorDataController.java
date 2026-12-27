package com.echomine.echomine.backend.controllers;
import com.echomine.echomine.backend.models.SensorData;
import com.echomine.echomine.backend.models.SensorDashboardSummary;
import com.echomine.echomine.backend.models.SensorReadingEntity;
import com.echomine.echomine.backend.services.SensorReadingService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensor-data") // All endpoints will be under this URL
public class SensorDataController {

    private static final Logger logger = LoggerFactory.getLogger(SensorDataController.class);
    private final SensorReadingService sensorReadingService;

    public SensorDataController(SensorReadingService sensorReadingService) {
        this.sensorReadingService = sensorReadingService;
    }

    /**
     * This endpoint receives sensor data from the frontend or simulator.
     * It expects a JSON object matching the SensorData class.
     * Example URL: POST http://localhost:8080/api/sensor-data
     */
    @PostMapping
    public ResponseEntity<SensorDataAccepted> receiveSensorData(@Valid @RequestBody SensorData data) {
        SensorReadingEntity saved = sensorReadingService.accept(data);
        logger.info("Stored sensor reading {} from {}", saved.getId(), saved.getSensorId());

        SensorDataAccepted response = new SensorDataAccepted(
                "Sensor data received successfully", saved.getId(), saved.getSensorId(),
                saved.getTimestamp(), saved.getReceivedAt());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<SensorReadingView>> latestReadings(
            @RequestParam(defaultValue = "50") int limit) {
        List<SensorReadingView> readings = sensorReadingService.latestReadings(limit).stream()
                .map(SensorReadingView::from)
                .toList();
        return ResponseEntity.ok(readings);
    }

    @GetMapping("/summary")
    public ResponseEntity<SensorDashboardSummary> dashboardSummary() {
        return ResponseEntity.ok(sensorReadingService.summary());
    }
}
