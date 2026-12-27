package com.echomine.echomine.backend.services;

import com.echomine.echomine.backend.models.SensorData;
import com.echomine.echomine.backend.models.SensorReadingEntity;
import com.echomine.echomine.backend.repositories.SensorReadingRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SensorReadingService {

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
}
