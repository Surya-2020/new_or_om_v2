package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.IbisNumberMapping;

import java.time.LocalDate;
import java.util.List;

public interface IbisNumberMappingCriteriaRepository {

    List<IbisNumberMapping> findActiveByIbisNumberMatchCriteria(String ecktype, LocalDate orderDate, long brandId, boolean active);

    List<IbisNumberMapping> findAllAvailableByBrand(boolean active, String brandName);
}
