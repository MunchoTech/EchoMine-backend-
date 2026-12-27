package com.echomine.echomine.backend.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import com.echomine.echomine.backend.models.SensorReadingEntity;
import java.time.Instant;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class SensorReadingRepositoryTests {

    @Autowired
    private SensorReadingRepository repository;

    @Test
    void savesMeasurementAndReceiveTimeForLaterDashboardQueries() {
        LocalDateTime measuredAt = LocalDateTime.parse("2026-12-23T10:15:30");
        Instant receivedAt = Instant.parse("2026-12-27T19:30:00Z");
        SensorReadingEntity saved = repository.save(new SensorReadingEntity(
                "MINE-001", 45.6, 78.9, 2.3, 101325.0, measuredAt, receivedAt));

        SensorReadingEntity restored = repository.findById(saved.getId()).orElseThrow();
        assertThat(restored.getSensorId()).isEqualTo("MINE-001");
        assertThat(restored.getTemperature()).isEqualTo(45.6);
        assertThat(restored.getTimestamp()).isEqualTo(measuredAt);
        assertThat(restored.getReceivedAt()).isEqualTo(receivedAt);
    }
}
