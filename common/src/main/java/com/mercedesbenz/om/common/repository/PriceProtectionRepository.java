package com.mercedesbenz.om.common.repository;


import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.repository.criteria.PriceProtectionCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceProtectionRepository extends JpaRepository<PriceProtection, Long>, PriceProtectionCriteriaRepository {

    List<PriceProtection> findAllByActiveEqualsAndBrandId(boolean active, long brandId);
}
