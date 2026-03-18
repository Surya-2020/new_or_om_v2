package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.OrderRequestValidation;

import java.util.List;
import java.util.Optional;

public interface OrderRequestValidationService {
    List<OrderRequestValidation> all(long brandId, String query);

    void deleteByIds(List<Long> ids);

    OrderRequestValidation createOrUpdate(OrderRequestValidation dto);

    Long getTimeSpan(long brandId, String range);

    Optional<OrderRequestValidation> findByRangeAndBrandIdAndActive(String range, long brandId, boolean active);
}
