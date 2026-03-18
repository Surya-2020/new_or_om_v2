package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.TechData;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechDataRepository extends JpaRepository<TechData, Long> {
    List<TechData> findAllByActiveAndBrandId(Boolean active, long brandId);

    Optional<TechData> findAllByActiveAndCustomerModelNameAndBrandId(boolean active, String customerModelName, long brandId);
}
