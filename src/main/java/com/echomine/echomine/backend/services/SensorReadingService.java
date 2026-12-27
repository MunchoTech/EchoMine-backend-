package com.echomine.echomine.backend.services;

import com.echomine.echomine.backend.models.SensorData;
import com.echomine.echomine.backend.models.SensorReadingEntity;
import com.echomine.echomine.backend.models.SensorDashboardSummary;
import com.echomine.echomine.backend.repositories.SensorReadingRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class SensorReadingService {

    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 100;

    private final SensorReadingRepository repository;
    private final Clock clock;

    @Autowired
    public SensorReadingService(SensorReadingRepository repository) {
        this(repository, Clock.systemUTC());
    }

    SensorReadingService(SensorReadingRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public SensorReadingEntity accept(SensorData reading) {
        SensorReadingEntity entity = new SensorReadingEntity(
                reading.getSensorId(),
                reading.getTemperature(),
                reading.getGasLevel(),
                reading.getVibration(),
                reading.getPressure(),
                reading.getTimestamp(),
                Instant.now(clock));
        return repository.save(entity);
    }

    public List<SensorReadingEntity> latestReadings(int limit) {
        if (limit < 1 || limit > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_PAGE_SIZE);
        }
        return repository.findAllByOrderByTimestampDescIdDesc(PageRequest.of(0, limit));
    }

    public SensorDashboardSummary summary() {
        return new SensorDashboardSummary(
                repository.count(),
                repository.countDistinctSensors(),
                repository.findFirstByOrderByTimestampDescIdDesc()
                        .map(SensorReadingEntity::getTimestamp)
                        .orElse(null));
    }
}
