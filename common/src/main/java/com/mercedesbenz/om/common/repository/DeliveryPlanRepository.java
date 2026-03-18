package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.repository.criteria.DeliveryPlanCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeliveryPlanRepository extends JpaRepository<DeliveryPlan, Long>, DeliveryPlanCriteriaRepository {
    Optional<DeliveryPlan> findByIdAndBrand_CustomerNumber(long id, String customerNumber);
}
