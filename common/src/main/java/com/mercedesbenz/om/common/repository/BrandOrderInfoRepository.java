package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.repository.criteria.BrandOrderInfoMetadataCriteriaRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandOrderInfoRepository extends JpaRepository<BrandAdditionalOrderInfo, Long>, BrandOrderInfoMetadataCriteriaRepository {

    BrandAdditionalOrderInfo findByBrand_Id(Long brandId);
}
