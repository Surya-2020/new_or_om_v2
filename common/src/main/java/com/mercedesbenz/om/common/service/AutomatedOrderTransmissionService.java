package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.BrandAdditionalOrderInfo;
import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.Order;

import java.util.List;

public interface AutomatedOrderTransmissionService {

   void transmitOrders(Long brandId , List<Order> orders);
   
   void transmitOrdersUsingStatelessSession(Long brandId , List<Order> orders, boolean isBulkOrder);
   
   void transmitOrdersToCesarViaDeliveryPlan(BrandAdditionalOrderInfo brandFeatures , List<Order> orders, CustomerInfo customerinfo);
   
   void transmitOrdersToCesar(BrandAdditionalOrderInfo brandFeatures,List<Order> orders, CustomerInfo customerinfo);
}
