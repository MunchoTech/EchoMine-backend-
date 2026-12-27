package com.echomine.echomine.backend.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.echomine.echomine.backend.repositories.SensorReadingRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class SensorDataControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SensorReadingRepository repository;

    @Test
    void acceptsAReadingWithValidSensorValues() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-001",
                                  "temperature": 45.6,
                                  "gasLevel": 78.9,
                                  "vibration": 2.3,
                                  "pressure": 101325,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sensor data received successfully"))
                .andExpect(jsonPath("$.readingId").isNumber())
                .andExpect(jsonPath("$.sensorId").value("MINE-001"))
                .andExpect(jsonPath("$.timestamp").value("2026-12-23T10:15:30"));
    }

    @Test
    void rejectsAReadingOutsideTheTemperatureRange() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-001",
                                  "temperature": 151,
                                  "gasLevel": 78.9,
                                  "vibration": 2.3,
                                  "pressure": 101325,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Sensor reading validation failed"))
                .andExpect(jsonPath("$.fieldErrors.temperature").value("temperature must not exceed 150 °C"));
    }

    @Test
    void rejectsMissingFieldsAndNegativeSensorValues() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-001",
                                  "temperature": 45.6,
                                  "gasLevel": -1,
                                  "vibration": 2.3,
                                  "pressure": 101325
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsAConsistentErrorWhenJsonCannotBeRead() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());
    }

    @Test
    void acceptsDocumentedBoundaryValues() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-EDGE",
                                  "temperature": 150,
                                  "gasLevel": 0,
                                  "vibration": 0,
                                  "pressure": 0.01,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sensorId").value("MINE-EDGE"));
    }

    @Test
    void rejectsTemperatureBelowMinimumAndZeroPressure() throws Exception {
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-LOW-TEMP",
                                  "temperature": -80.1,
                                  "gasLevel": 0,
                                  "vibration": 0,
                                  "pressure": 1,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.temperature").exists());

        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-ZERO-PRESSURE",
                                  "temperature": 20,
                                  "gasLevel": 0,
                                  "vibration": 0,
                                  "pressure": 0,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.pressure").exists());
    }

    @Test
    void rejectsOutOfRangeHistoryLimitsWithFieldDetails() throws Exception {
        mockMvc.perform(get("/api/sensor-data").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request parameters are invalid"))
                .andExpect(jsonPath("$.fieldErrors.limit").value("limit must be between 1 and 100"));
    }

    @Test
    void summarizesStoredReadingsForTheDashboard() throws Exception {
        repository.deleteAll();
        mockMvc.perform(post("/api/sensor-data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sensorId": "MINE-SUMMARY",
                                  "temperature": 30,
                                  "gasLevel": 12,
                                  "vibration": 0.5,
                                  "pressure": 100000,
                                  "timestamp": "2026-12-23T10:15:30"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/sensor-data/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReadings").value(1))
                .andExpect(jsonPath("$.sensorCount").value(1))
                .andExpect(jsonPath("$.lastReadingAt").value("2026-12-23T10:15:30"));
    }

    @Test
    void servesDashboardMarkupAndStylesFromTheApplication() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<h1 id=\"page-title\">Overview</h1>")));

        mockMvc.perform(get("/dashboard.css"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("text/css")))
                .andExpect(content().string(containsString("--accent")));
    }
}
