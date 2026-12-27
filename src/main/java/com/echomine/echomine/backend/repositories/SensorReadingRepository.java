package com.echomine.echomine.backend.repositories;

import com.echomine.echomine.backend.models.SensorReadingEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface SensorReadingRepository extends JpaRepository<SensorReadingEntity, Long> {

    List<SensorReadingEntity> findAllByOrderByTimestampDescIdDesc(Pageable pageable);

    Optional<SensorReadingEntity> findFirstByOrderByTimestampDescIdDesc();

    @Query("select count(distinct reading.sensorId) from SensorReadingEntity reading")
    long countDistinctSensors();
}
