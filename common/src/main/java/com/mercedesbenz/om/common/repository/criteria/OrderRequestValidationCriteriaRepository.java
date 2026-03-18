package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.OrderRequestValidation;

import java.util.List;

public interface OrderRequestValidationCriteriaRepository {
    List<OrderRequestValidation> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query);
}
