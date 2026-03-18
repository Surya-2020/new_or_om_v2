package com.mercedesbenz.om.common.repository.criteria;//package com.mercedesbenz.om.common.repository.criteria;


import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CustomerInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.FinalDispatchInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderIndicationDeliveryDate;
import com.mercedesbenz.om.common.entity.*;

import java.util.List;

public interface BrandOrderInfoMetadataCriteriaRepository {
    List<OrderCountryInfo> findAllCountryInfoByLanguageCode(String languageCode);


    List<OrderCustomerInfo> findAllCustomerInfoByLanguageCode(String languageCode);

    List<OrderCommercialInfo> findAllCommercialInfoByLanguageCode(String languageCode);

    List<OrderFinalDispatchInfo> findAllFinalDispatchInfoByLanguageCode(String languageCode);

    List<OrderIndicationOfDeliveryDate> findAllOrderIndicationInfoByLanguageCode(String languageCode);
}
