package com.echomine.echomine.backend.repositories;

import com.echomine.echomine.backend.models.SensorReadingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorReadingRepository extends JpaRepository<SensorReadingEntity, Long> {
}
