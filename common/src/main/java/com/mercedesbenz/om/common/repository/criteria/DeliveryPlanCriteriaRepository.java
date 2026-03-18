package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.DeliveryPlan;
import java.util.List;
import java.util.Optional;

public interface DeliveryPlanCriteriaRepository {

  Optional<DeliveryPlan> findLatestVersionByYearAndBrandId(int year, long brandId);

  Optional<DeliveryPlan> findPreviousApprovedVersionByYearAndBrandId(int year, long brandId);

  List<DeliveryPlan> findByYearAndVersionAndCustomerNumber(int year, Long version,
      String customerNumber);

  List<DeliveryPlan> findAllVersionsByYearAndBrandId(int year, long brandId);
}
