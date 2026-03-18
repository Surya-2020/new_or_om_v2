package com.mercedesbenz.om.common.repository;


import com.mercedesbenz.om.common.entity.OptionalCode;
import com.mercedesbenz.om.common.repository.criteria.OptionalCodeCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OptionalCodeRepository extends JpaRepository<OptionalCode, Long>, OptionalCodeCriteriaRepository {
    List<OptionalCode> findAllByBaumusterInAndActive(List<String> baumusterPrefixes, boolean active);

    List<OptionalCode> findAllByActiveAndBrandId(boolean active, long brandId);
}
