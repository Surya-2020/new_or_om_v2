package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.DeliveryLocation;
import java.util.List;

public interface DeliveryLocationCriteriaRepository {

  List<DeliveryLocation> findAllByBrandIdAndQuery(long brandId, String query, boolean active);

  long countByTosKeyAndBaumusterAndBrandIdAndActive(String tosKey, String baumuster, long brandId,
      boolean active);

  long countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(long id, String tosKey, String baumuster, long brandId,
                                                                  boolean active);
}
