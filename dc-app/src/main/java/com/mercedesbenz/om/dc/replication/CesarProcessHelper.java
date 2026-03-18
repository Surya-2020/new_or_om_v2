package com.mercedesbenz.om.dc.replication;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_NOT_CONFIRMED_MESSAGE;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_FACTORY_ORDER_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_PRIMARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_PRODUCTION_COMPLETED_CODE_VALUES;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_SECONDARY_STATUS_KEY;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_DISPATCHED_VALUE;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_EXISTS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_VEHICLE_IDENTIFIER_NONEXISTENT;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_WORKBOX_ERROR_CODE_MESSAGE;
import static com.mercedesbenz.om.common.util.OmConstants.EXTRA_COSTS;
import static com.mercedesbenz.om.common.util.OmConstants.PRICE_CHANGED_ERROR;
import static com.mercedesbenz.om.common.util.OmConstants.ES;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.CostsDiscounts;
import com.mercedesbenz.om.common.dto.DistributionInfo;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.cesar.OrderInfo;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.BaumusterUtils;
import com.mercedesbenz.om.common.util.PriceUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CesarProcessHelper {

  private final OrderOptionsUpdateService orderOptionsUpdater;
  private final OrderService orderService;
  private final DeliveryLocationRepository deliveryLocationRepository;


  public void updateOrderWithCesarReplicationData(Order order, OrderReplication replicationData) {
    log.info("Error reason: {}", order.getErrorReason());
    order.setErrorReason(null);
    var isSpain=ES.equalsIgnoreCase(replicationData.getCountryPlant());
    if (nonNull(replicationData)) {
      order.setPlantId(replicationData.getCountryPlant());

      OrderInfo orderInfo = replicationData.getOrderInfo();
      if (nonNull(orderInfo)) {
        updateOrderInfo(orderInfo, order);
      }
      DistributionInfo distributionInfo = replicationData.getDistributionInfo();
      if (nonNull(distributionInfo)) {
        updateDistributionInfo(distributionInfo, order,isSpain);
      }
      orderOptionsUpdater.updateOptions(order, replicationData);
      if (nonNull(order.getPriceChange()) && Boolean.TRUE.equals(order.getPriceChange())) {
        order.setErrorReason(PRICE_CHANGED_ERROR);
      }
      PricingData pricingData = replicationData.getPricingData();
      if (nonNull(pricingData)) {
        updatePriceInfo(pricingData, order, replicationData.getConfigurationInfo(),replicationData.getCostsDiscounts());
      }
      setErrorReason(orderInfo, order);
      order.setTransferTimestamp(Instant.now());
      order.setReplicationTimestamp(Instant.now());
      orderService.setStatusAndSave(order);
    }
  }

  private void setErrorReason(OrderInfo orderInfo, Order order) {
    if (nonNull(orderInfo)) {
      if (CESAR_VEHICLE_IDENTIFIER_NONEXISTENT.equals(orderInfo.getIdrIndicator())
          && CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS.equals(orderInfo.getPrimaryStatus())) {
        order.setErrorReason(CESAR_FACTORY_ORDER_NOT_CONFIRMED_MESSAGE);
      } else if (CESAR_VEHICLE_IDENTIFIER_EXISTS.equals(orderInfo.getIdrIndicator())) {
        order.setErrorReason(CESAR_WORKBOX_ERROR_CODE_MESSAGE);
      }
    }
  }

  private void updatePriceInfo(PricingData pricingData, Order order,
      ConfigurationInfo configurationInfo, CostsDiscounts costsDiscount) {
    order.setBaseVehiclePrice(
        nonNull(configurationInfo.getBaumusterPrice())
            ? BigDecimal.valueOf(configurationInfo.getBaumusterPrice())
            : null);
    order.setTotalVehiclePrice(nonNull(pricingData.getListPriceVehicle())
        ? pricingData.getListPriceVehicle()
        : null);
    order.setAdditionalOptionsPrice(getOptionsPrice(order.getOptions()));
    order.setNetOrderValue(nonNull(pricingData.getNetPrice())
        ? pricingData.getNetPrice()
        : null);
    
    PriceUtils.setNetVehiclePriceAndTransportationCost(order,costsDiscount);

  }

  private Double getOptionsPrice(List<VehicleConfigurationEquipmentDto> optionList) {
    if (nonNull(optionList) && !optionList.isEmpty()) {
      return optionList.stream()
                       .filter(option -> nonNull(option)
                           && !EXTRA_COSTS.equalsIgnoreCase(option.getComponentType()))
                       .mapToDouble(e -> e.getPriceInformation()
                                          .getNetPrice())
                       .sum();
    }
    return null;
  }

  private void updateDistributionInfo(DistributionInfo distributionInfo, Order order, boolean isSpain) {
    order.setChangeabilityDate(distributionInfo.getBaumusterFreezeDate());
    if (!isSpain && isNull(order.getDeliveryLocation()) && nonNull(
        distributionInfo.getPhysicalLocation()) && nonNull(
        order.getTosKey())) {
      order.setDeliveryLocation(saveAndGetDeliveryLocation(distributionInfo.getPhysicalLocation(),
          order.getBrand(), order.getTosKey(), BaumusterUtils.first4Digits(order.getBaumuster())));
    }
  }

  private void updateOrderInfo(OrderInfo orderInfo, Order order) {
    Optional.ofNullable(order.getDeliveryDateQuota())
            .ifPresent(order::setOldDeliveryDateQuota);
    order.setTosKey(orderInfo.getShipToParty());
    order.setNumber(orderInfo.getCommissionNumber());
    order.setCalculatedProductionDateTo(orderInfo.getConfirmedProductionDate());
    order.setPlannedDeliveryDate(orderInfo.getPlannedFactoryDispatch());
    order.setVehicleProductionStartDate(orderInfo.getAssemblyDate());

    if (isProductionCompleted(orderInfo)) {
      LocalDate vehicleProductionEndDate = orderInfo.getFinalInspectionDate();
      order.setVehicleProductionEndDate(vehicleProductionEndDate);
      log.info(
          "Replication message for commissionNumber={} has finalInspectionDate(vehicleProductionEndDate)={}",
          orderInfo.getCommissionNumber(), vehicleProductionEndDate);
    }

    order.setDeliveryDateQuota(orderInfo.getRpdDate());
    order.setInvoiceDate(orderInfo.getInvoiceDate());
    order.setInvoiceNo(orderInfo.getInvoiceNumber());
	order.setDeltaWeight(Optional.ofNullable(orderInfo.getWeightOfAdditionalEquipment())
			.map(deltaWeight -> Double.valueOf(deltaWeight)).orElse(null));
    order.setVin(orderInfo.getChassisNumber());
    order.setRegistrationCertificateNumber(orderInfo.getRegNumber());
    order.setRegistrationCertificateDispatchDate(orderInfo.getRegDate());
    order.setRequestedDeliveryDateFrom(orderInfo.getRhdFrom());
    order.setRequestedDeliveryDateTo(orderInfo.getRhdTo());
    order.setBodyBuilderName(orderInfo.getBodyBuilderName());
    order.setBodyBuilderNumber(orderInfo.getBodyBuilder());
    order.setMetadata(updateAdditionalInfo(orderInfo, order.getMetadata()));
    if (CESAR_VEHICLE_DISPATCHED_VALUE.equalsIgnoreCase(orderInfo.getPrimaryStatus())) {
      LocalDate finalDispatchDate = orderInfo.getFinalDispatchDate();
      order.setVehicleDispatchDate(finalDispatchDate);
      log.info(
          "Replication message for commissionNumber={} has finalDispatchDate(vehicleDispatchDate)={}",
          orderInfo.getCommissionNumber(), finalDispatchDate);

    }
  }

  private static boolean isProductionCompleted(OrderInfo orderInfo) {
    String factoryOrderStatus = Optional.ofNullable(orderInfo.getFactoryOrderStatus())
                                        .orElse(StringUtils.EMPTY);
    boolean isProductionCompleted = CESAR_PRODUCTION_COMPLETED_CODE_VALUES
        .stream()
        .anyMatch(factoryOrderStatus::equalsIgnoreCase);
    log.info(
        "Replication message for commissionNumber={} has factoryOrderStatus={}, indicating productionCompleted={}",
        orderInfo.getCommissionNumber(), factoryOrderStatus, isProductionCompleted);
    return isProductionCompleted;
  }

  private static Map<String, String> updateAdditionalInfo(OrderInfo orderInfo,
      Map<String, String> additionalInfo) {
    if (isNull(additionalInfo)) {
      additionalInfo = new HashMap<>();
    }
    additionalInfo.put(CESAR_PRIMARY_STATUS_KEY, orderInfo.getPrimaryStatus());
    additionalInfo.put(CESAR_SECONDARY_STATUS_KEY, orderInfo.getIdrIndicator());
    additionalInfo.put(CESAR_FACTORY_ORDER_STATUS_KEY, orderInfo.getFactoryOrderStatus());
    return additionalInfo;
  }

  private DeliveryLocation saveAndGetDeliveryLocation(
      String locationName,
      Brand brand,
      String tosKey,
      String baumusterPrefix) {
    DeliveryLocation deliveryLocation = DeliveryLocation.builder()
                                                        .baumuster(baumusterPrefix)
                                                        .tosKey(tosKey)
                                                        .name(locationName)
                                                        .active(ACTIVE)
                                                        .brand(brand)
                                                        .build();
    deliveryLocationRepository.save(deliveryLocation);
    return deliveryLocation;
  }

  public void setCesarResponse(Order order, OrderResponse orderResponseDto) {
    if (nonNull(orderResponseDto)) {

      com.mercedesbenz.om.common.dto.OrderInfo orderInfo = orderResponseDto.getOrderInfo();
      if (nonNull(orderInfo)
          && nonNull(orderInfo.getErrorCode())
          && nonNull(orderInfo.getErrorDescription())) {
        String errorReason =
            orderInfo.getErrorCode() + StringUtils.SPACE + orderInfo.getErrorDescription();
        order.setErrorReason(errorReason);
      }
      order.setTransferTimestamp(Instant.now());
      orderService.setStatusAndSave(order);

    }

  }

}
