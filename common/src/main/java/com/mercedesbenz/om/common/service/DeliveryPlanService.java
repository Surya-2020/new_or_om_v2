package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.entity.json.VehicleRequest;
import com.mercedesbenz.om.common.enumeration.FileType;
import java.util.List;


public interface DeliveryPlanService {

  DeliveryPlan internalSearch(long brandId, int year, String language);

  DeliveryPlan externalSearch(long brandId, int year, String language);

  DeliveryPlan save(long id, DeliveryPlanStatus status, List<VehicleRequest> request);

  List<DeliveryPlan> findByYearAndVersionAndCustomerNumber(Integer year, Long version,
      String customerNumber);

  Long approve(long version, String customerNumber);

  byte[] export(long brandId, int year, FileType fileType);

  Long updateComment(long id, String comment);

  DeliveryPlan findById(long id);

  List<Order> createOrdersFromDeliveryPlan(long deliveryPlanId);

  List<DeliveryPlan> history(long brandId, int year, String language);

  DeliveryPlan patch(long id, String jsonNode);

  String getFileName(long brandId, int year, String fileName);
}
