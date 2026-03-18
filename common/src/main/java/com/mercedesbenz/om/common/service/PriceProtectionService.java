package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.PriceProtectionDetailsDto;
import com.mercedesbenz.om.common.dto.SessionPriceProtectionDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.PriceProtection;
import java.time.LocalDate;
import java.util.List;

public interface PriceProtectionService {

    PriceProtectionDetailsDto all(long brandId, String query);
    void updatePricingDateDefaultSettings(long brandId, String pricingDate);

    PriceProtection findById(long id);

    void deleteByIds(List<Long> ids);

    PriceProtection create(PriceProtection priceProtection);

    PriceProtection update(long id, PriceProtection priceProtection);

    List<PriceProtection> createOrUpdate(List<PriceProtection> priceProtectionList);

    PriceProtection findByBrandId(Long brandId);

    LocalDate getPricingDate(Brand brand, LocalDate requestedDeliveryDate, LocalDate orderDate);

    SessionPriceProtectionDto getPriceProtectionDetails(Brand brand, LocalDate requestDeliveryDate, LocalDate now);
}
