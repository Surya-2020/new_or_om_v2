package com.mercedesbenz.om.common.repository.criteria;


import com.mercedesbenz.om.common.entity.ZwangsVerbindung;

import com.mercedesbenz.om.common.enumeration.AbhType;
import java.time.LocalDate;
import java.util.List;

public interface ZwangsVerbindungCriteriaRepository {
    List<ZwangsVerbindung> findAllByActiveEqualsAndBrandIdAndMbCodeIsNullAndQuery(boolean active, long brandId, String query);

    List<ZwangsVerbindung> findAllByActiveAndOfferValidToLessThan(boolean active, LocalDate date);

  List<ZwangsVerbindung> findAllByBodyBuilderCriteria(List<String> legacyCodeFiveOrderCodes, boolean active, AbhType abhType, String baumuster, LocalDate requestedDeliveryDate);
}
