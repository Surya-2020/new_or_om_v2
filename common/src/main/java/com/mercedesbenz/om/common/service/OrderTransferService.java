package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;

public interface OrderTransferService {

  void transfer(Order order);
  
  void transferWithCesar(Order order, BrandAdditionalOrderInfo brandFeatures, CustomerInfo customerinfo);
}
