package com.echomine.echomine.backend.repositories;

import com.echomine.echomine.backend.models.SensorReadingEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SensorReadingRepository extends JpaRepository<SensorReadingEntity, Long> {

    List<SensorReadingEntity> findAllByOrderByTimestampDescIdDesc(Pageable pageable);
}
