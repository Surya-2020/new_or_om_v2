package com.mercedesbenz.om.common.repository;


import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.repository.criteria.OrderRequestValidationCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRequestValidationRepository extends JpaRepository<OrderRequestValidation, Long>, OrderRequestValidationCriteriaRepository {
    Optional<OrderRequestValidation> findByRangeAndBrandIdAndActive(String range, long brandId, boolean active);
}
