package com.echomine.echomine.backend.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SensorDataControllerTests {

    @Autowired
    private MockMvc mockMvc;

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
}
