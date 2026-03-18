package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Plant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantRepository extends JpaRepository<Plant, Long> {

  Optional<Plant> findByPlantId(String plantId);
}
