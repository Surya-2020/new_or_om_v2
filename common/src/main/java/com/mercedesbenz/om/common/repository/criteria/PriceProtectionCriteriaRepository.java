package com.mercedesbenz.om.common.repository.criteria;


import com.mercedesbenz.om.common.entity.PriceProtection;

import java.util.List;
import java.util.Optional;

public interface PriceProtectionCriteriaRepository {
    List<PriceProtection> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query);

    Optional<PriceProtection> findLatestByActiveEqualsAndBrandName(boolean active, String brandName);
}
