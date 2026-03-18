package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.HERMES_NAME;

import com.mercedesbenz.om.common.client.VanBdiClient;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.bdi.CustomerData;
import com.mercedesbenz.om.common.dto.bdi.createorder.Afab;
import com.mercedesbenz.om.common.dto.bdi.createorder.CustomerPreference;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderConfigurations;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderContracts;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderCreationRequest;
import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.CountryInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.FinalDispatchInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.order.option.VanBdiOptionsFormatter;
import com.mercedesbenz.om.common.order.transfer.VanBdiOrderId;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.service.OrderVanBdiCreationService;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import static java.util.Objects.nonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderVanBdiCreationServiceImpl implements OrderVanBdiCreationService {

  private static final DateTimeFormatter YYYY_MM_DD_DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern(OmConstants.YYYY_MM_DD);
  private final VanBdiClient vanBdiClient;
  private final BrandOrderInfoService brandOrderInfoService;

  @Override
  public void create(Order order) {
    String commissionNumber = order.getNumber();
    log.info("VanBDI Order creation for order with commission number {} started", commissionNumber);
    try {
      order.setTransmissionFailure(false);
      OrderTransmission brandOrderInfo = getOrderTransmissionSettings(order.getBrand());
      OrderCreationRequest orderCreationRequest = createOrderCreationRequestFor(order,
          brandOrderInfo);
      var recordMetadata=vanBdiClient.sendRequest(getMessageKeyFor(order), orderCreationRequest);
	  if(nonNull(recordMetadata)) {
			order.setCreatedInAfab(true);
			order.setTransferTimestamp(Instant.now());
			order.incrementAfabProcessCount();
			order.setLastModifiedBy(HERMES_NAME);
		}else {
			order.setTransmissionFailure(true);
		}
    } catch (Exception e) {
      log.error("Error occurred in VanBdi flow : {}", e.getMessage());
      log.error("Stack trace: {}" ,Arrays.toString(e.getStackTrace()));
      order.setTransmissionFailure(true);
    }
    log.info("VanBDI Order creation for order with id {} ended", commissionNumber);
  }

  private static String getMessageKeyFor(Order order) {
    return new VanBdiOrderId(order.getId()).mapToMessageKey();
  }

  private OrderTransmission getOrderTransmissionSettings(Brand brand) {
    return brandOrderInfoService.getOrderTransmissionSettings(brand.getId())
                                .getOrderTransmission();
  }

  private static OrderCreationRequest createOrderCreationRequestFor(Order order,
      OrderTransmission brandOrderInfo) {
    return OrderCreationRequest.builder()
                               .afab(createAfabFor(order, brandOrderInfo))
                               .orderConfigurations(createOrderConfigurationsFor(order))
                               .orderContracts(createOrderContractsFor(order))
                               .customerPreference(mapCustomerPreference(order))
                               .customerData(mapCustomerData(order, brandOrderInfo))
                               .build();
  }

  private static List<CustomerPreference> mapCustomerPreference(Order order) {
    return OptionPicker.filterCustomerOptionCodes(order.getOptions())
                       .stream()
                       .map(CustomerPreference::new)
                       .toList();
  }

  private static List<CustomerData> mapCustomerData(Order order, OrderTransmission brandOrderInfo) {
    return List.of(
        createCustomerDataFor(brandOrderInfo.getCompanyName()),
        createCustomerDataFor(order.getExternalOrderId()),
        createCustomerDataFor(getCustomerModelName(order, brandOrderInfo))
    );
  }

  private static CustomerData createCustomerDataFor(String brand) {
    return CustomerData.builder()
                       .name(brand)
                       .build();
  }

  private static OrderContracts createOrderContractsFor(Order order) {
    String formattedRequestedDeliveryDateTo = YYYY_MM_DD_DATE_TIME_FORMATTER
        .format(order.getRequestedDeliveryDateTo());
    return OrderContracts.builder()
                         .requestedProductionDateFrom(formattedRequestedDeliveryDateTo)
                         .calculatedProductionDateFrom(formattedRequestedDeliveryDateTo)
                         .build();
  }

  private static OrderConfigurations createOrderConfigurationsFor(Order order) {
    return OrderConfigurations.builder()
                              .baumuster(order.getBaumuster())
                              .nationalSalesType(order.getNst())
                              .orderConfigEquipments(mapOptions(order))
                              .orderId(getMessageKeyFor(order))
                              .build();
  }

  private static List<OrderConfigEquipment> mapOptions(Order order) {
    return VanBdiOptionsFormatter.format(order)
                                 .stream()
                                 .map(OrderVanBdiCreationServiceImpl::map)
                                 .toList();
  }


  private static OrderConfigEquipment map(
      VehicleConfigurationEquipmentDto vehicleConfigurationEquipmentDto) {
    return OrderConfigEquipment.builder()
                               .code(vehicleConfigurationEquipmentDto.getCode())
                               .codeType(vehicleConfigurationEquipmentDto.getCodeType())
                               .build();
  }

  private static Afab createAfabFor(Order order, OrderTransmission brandOrderInfo) {
    Brand brand = order.getBrand();

    return Afab
        .builder()
        .registrationCertificateRecipient(brandOrderInfo.getRegistrationCertRecipient())
        .customerStreet(brandOrderInfo.getStreet())
        .customerZipCode(brandOrderInfo.getPostCode())
        .customerCity(brandOrderInfo.getCity())
        .customerCountry(getCustomerCountry(brandOrderInfo.getCountry()))
        .customerCountryCode(getCustomerCountryCode(brandOrderInfo.getCountry()))
        .orderCreationDate(getFormattedCreationDate(order))
        .commissionNumber(order.getNumber())
        .customerNumber(brand.getCustomerNumber())
        .consumingMarket(OrderMapper.INSTANCE.mapMarket(order.getConsumingMarket()))
        .totalBodymountingWeight(String.valueOf(order.getDeltaWeight()
                                                     .intValue()))
        .extRefNumber(order.getExternalOrderId())
        .customerModelName(getCustomerModelName(order, brandOrderInfo))
        .stockVehicleFlag(getStockCode(brandOrderInfo.getStockCode()))
        .priorScheduleFlag(Boolean.FALSE)
        .registrationFlag(getRegistrationCertControl(brandOrderInfo.getRegistrationCertControl()))
        .tOSKey(order.getTosKey())
        .build();
  }

  private static String getCustomerCountryCode(CountryInfo countryInfo) {
	  return Objects.nonNull(countryInfo) ? countryInfo.getCode() : null;
}

private static String getFormattedCreationDate(Order order) {
    ZonedDateTime createdDate = order.getCreatedDate();
    return YYYY_MM_DD_DATE_TIME_FORMATTER.format(createdDate);
  }

  private static String getCustomerModelName(Order order, OrderTransmission brandOrderInfo) {
    return brandOrderInfo.getIsPortfolioModelName() ? order.getCustomerModelName() : null;
  }

  private static String getStockCode(CommercialInfo commercialInfo) {
    return Objects.nonNull(commercialInfo) ? commercialInfo.getStockCode() : null;
  }

  private static String getRegistrationCertControl(FinalDispatchInfo finalDispatchInfo) {
    return Objects.nonNull(finalDispatchInfo) ? finalDispatchInfo.getCode() : null;
  }

  private static String getCustomerCountry(CountryInfo countryInfo) {
    return Objects.nonNull(countryInfo) ? countryInfo.getName() : null;
  }
}
