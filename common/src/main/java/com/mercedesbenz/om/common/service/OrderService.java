package com.mercedesbenz.om.common.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mercedesbenz.om.common.dto.ExternalOrderId;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;

import com.mercedesbenz.om.common.dto.CreateOrderRequestDto;
import com.mercedesbenz.om.common.dto.MasterDataOrderRequest;

import com.mercedesbenz.om.common.dto.SessionOrderRequest;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsBestlogResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1BwfpsOrderResponse;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.repository.projection.CountPerMonthProjection;


public interface OrderService {

  Order findById(long id);

  Optional<Order> findByOrderNumber(String orderNum);

  Optional<Order> findByCommissionNumber(String commissionNumber);

  List<Order> findByBrandId(long brandId);

  List<Order> findByBrandIdAndInCommissionRange(long brandId, long commissionNumberFrom,
      long commissionNumberTo);

  Page<Order> findAllByExternalReferenceNumberAndVisible(String externalReferenceNumber,
      boolean visible, String customerNumber,
      int page, int pageSize, String sort, String direction);

  List<Order> findAllByExternalReferenceNumberAndVisible(String externalReferenceNumber,
      boolean visible, String customerNumber);

  Order findByNumberAndVisible(String number, String customerNumber, boolean visible);

  Order create(String customerNumber, ApiV1OrderRequest request);

  Order create(String customerNumber, ApiV1RmhOrderRequest request);

  Order update(String number, String customerNumber, ApiV1OrderRequest request);

  List<Order> createFromMasterData(MasterDataOrderRequest request);

  List<Order> create(SessionOrderRequest request);

  List<String> expandRanges(List<ExternalOrderId> externalOrderIds);

  List<CountPerMonthProjection> countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(
      String baumuster, String nst, long brandId, String color, int year);

  List<Order> saveAll(List<Order> orders);

  Order setStatusAndSave(Order order);
  
  Order setStatusAndSaveForRestoreAmendment(Order order);

  List<Order> setStatusAndSave(List<Order> orders);

  ApiV1BwfpsOrderResponse check(String customerNumber, ApiV1BwfpsOrderRequest request);

  ApiV1BwfpsBestlogResponse create(String customerNumber, ApiV1BwfpsOrderRequest request);

  void setAfabProcessCount(Order order);

  String generateCommissionNumber(String baumuster, Brand brand, int year);

  Optional<Order> getForCommissionNumber(String commissionNumber);
  
  Optional<Order> getForCommissionNumberActive(String commissionNumber);

  List<Order> getAllOrdersWithStatusOrange(String customerNumber);

  void updateOrangeOrderStatusByCommissionNumber(String сommissionNumber, String customerNumber);

  void updateOrangeOrdersStatus(Set<String> сommissionNumbers, String customerNumber);

  void updateSixtOrdersWithColorCodes();

  void copyConfigurationForSixtOrders(String commissionNumberFrom, String commissionNumberTo);

  void toggleAddedOptions(long brandId, String commissionNumberFrom, String commissionNumberTo);

  Order save(Order orders);

  Double calculateBodybuilderWorkCost(List<VehicleConfigurationEquipmentDto> options,
      String baumuster,
      LocalDate requestedDeliveryDateFrom);

  Optional<String> getCommissionNumber(Brand brand, String baumuster, int year);

  CreateOrderRequestDto createOrderRequest(Long portfolioId);

  void updateOrders(Long brandId, List<String> commissionNumbers);

  void processOrders(Long brandId, String commissionNumberFrom, String commissionNumberTo, List<String> commissionNumbers);

  void adjustCommissionNumbers(Long brandId, Long portfolioId, String baumuster, int seqStart, int seqEnd);

  List<Order> createClone(SessionOrderRequest request);

  void executeOrderMatching(List<Long> orderIds);

  void reconcileOrderConfigs(List<String> commissionNumbers);

  void updatePriceDetails(Order order);
  
  List<Order> getAllOrdersFromCommissionNumber(List<String> commissionNumbers, Long brandId);
  
  List<Order> getAllOrdersFromExtOrderId(List<String> extOrderIds,Long brandId);
  
  List<Order> getAllOrdersFromOrderDate(List<LocalDate> dates,Long brandId);
}
