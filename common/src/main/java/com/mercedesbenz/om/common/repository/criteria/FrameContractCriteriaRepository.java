package com.mercedesbenz.om.common.repository.criteria;

import com.mercedesbenz.om.common.entity.FrameContract;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface FrameContractCriteriaRepository {

    List<FrameContract> findAllByBrandIdAndQuery(long brandId, String query, boolean active);

    List<FrameContract> findAllByYearAndBrandIdAndActive(int year, long brandId, boolean active);
    
    long getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(Long id, String contractNumber, LocalDate validFrom, LocalDate validTo, boolean active);
    
    long getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(Long id, String contractNumber, LocalDate validFrom, LocalDate validTo, boolean active);
}
