package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.OptionalCode;

import java.util.List;

public interface OptionalCodeCriteriaRepository {
    List<OptionalCode> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query);
}
