package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.entity.Plant;
import com.mercedesbenz.om.common.repository.PlantRepository;
import com.mercedesbenz.om.common.service.PlantIdMappingService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlantIdMappingServiceImpl implements PlantIdMappingService {

  private final PlantRepository repository;

  @Override
  public Optional<Plant> findPlantFor(String plantId) {
    return repository.findByPlantId(plantId);
  }
}

