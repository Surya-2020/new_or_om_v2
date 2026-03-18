package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.CustomerInfo;

public interface CustomerInfoService {

	CustomerInfo getCustomerInfoByBrandId(long id);

  CustomerInfo createCustomerInfo(CustomerInfo customerInfo);

  CustomerInfo updateCustomerInfo(CustomerInfo customerInfo);

    Boolean toggleStockFlag(long brandId);
}
