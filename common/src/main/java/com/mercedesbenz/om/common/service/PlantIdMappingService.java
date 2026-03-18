package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.Plant;
import java.util.Optional;

public interface PlantIdMappingService {


  Optional<Plant> findPlantFor(String plantId);
}
