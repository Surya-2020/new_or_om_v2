package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.repository.criteria.IbisNumberMappingCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IbisNumberMappingRepository extends JpaRepository<IbisNumberMapping, Long>, IbisNumberMappingCriteriaRepository {

    List<IbisNumberMapping> findAllByActiveEqualsAndBrandId(boolean active, long brandId);

    Optional<IbisNumberMapping> findTopByIbisNumberAndActive(String ibisNumber, boolean active);

    Optional<IbisNumberMapping> findByIbisNumber(String ibisNumber);
}
