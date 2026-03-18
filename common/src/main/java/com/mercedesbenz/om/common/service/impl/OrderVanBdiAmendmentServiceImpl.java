package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.AMENDMENT_RETRY_LIMIT;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION_FLAG;
import static com.mercedesbenz.om.common.util.OmConstants.HERMES_NAME;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import com.mercedesbenz.om.common.client.VanBdiClient;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.bdi.CustomerData;
import com.mercedesbenz.om.common.dto.bdi.amendment.Afab;
import com.mercedesbenz.om.common.dto.bdi.amendment.CustomerPreference;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderAmendmentRequest;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderConfigurations;
import com.mercedesbenz.om.common.dto.bdi.amendment.OrderContracts;
import com.mercedesbenz.om.common.dto.ordertransmission.CommercialInfo;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderTransmission;
import com.mercedesbenz.om.common.dto.ordertransmission.OrderMatching;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.order.option.VanBdiOptionsFormatter;
import com.mercedesbenz.om.common.order.transfer.VanBdiOrderId;
import com.mercedesbenz.om.common.service.BrandOrderInfoService;
import com.mercedesbenz.om.common.order.time.VanBdiRequestedDeliveryDateCalculator;
import com.mercedesbenz.om.common.service.OrderVanBdiAmendmentService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderVanBdiAmendmentServiceImpl implements OrderVanBdiAmendmentService {

  private static final DateTimeFormatter YYYY_MM_DD_DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern(OmConstants.YYYY_MM_DD);
  private static final String STOCK_VEHICLE_FLAG = "01";

  private final VanBdiClient vanBdiClient;
  private final OrderAmendmentVersionService versionService;
  private final BrandOrderInfoService brandOrderInfoService;

  @Override
  public void amend(Order order) {
    boolean orderInWorkbox = isOrderInWorkbox(order);
    boolean retryable = isRetryable(order);
    if (!orderInWorkbox && retryable) {
      order.setTransferRequestTimestamp(Instant.now());
      amendWithVanBdi(order);
    }
    if (orderInWorkbox) {
      throw new UnsupportedOperationException(
          "Status is in workbox state hence it can not be sent");
    }
    if (!retryable) {
      throw new UnsupportedOperationException(
          "Retry count is greater than 4 hence order cannot be sent");

    }
  }

  private static boolean isRetryable(Order order) {
    Long afabProcessCount = order.getAfabProcessCount();
    return isNull(afabProcessCount) || afabProcessCount <= AMENDMENT_RETRY_LIMIT;
  }

  private static boolean isOrderInWorkbox(Order order) {
    return StatusState.WORKBOX.equals(order.getStatus()
                                           .getState());
  }

  private void amendWithVanBdi(Order order) {
    String commissionNumber = order.getNumber();
    log.info("VanBDI Order amendment for order with commission number {} started",
        commissionNumber);
    try {
      order.setTransmissionFailure(false);
      OrderTransmission brandOrderInfo = getOrderTransmissionSettings(order.getBrand());
      OrderAmendmentRequest orderAmendmentRequest = createOrderAmendmentRequestFor(order,
              brandOrderInfo);
 
      var recordMetadata=vanBdiClient
          .sendRequest(getMessageKeyFor(order), orderAmendmentRequest);
      if(nonNull(recordMetadata)) {
          order.setCreatedInAfab(true);
          order.setTransferTimestamp(Instant.now());
          order.setLastModifiedBy(HERMES_NAME);
			if (!OrderConfirmationUtils.isOrderConfirmationEnabled(order))
				order.incrementAfabProcessCount();
      }else {
    	  order.setTransmissionFailure(true);
    	  }

    } catch (Exception e) {    
      log.error("Error occurred in VanBdi flow: {}", e.getMessage());
      log.error("Stack trace: {}" ,Arrays.toString(e.getStackTrace()));
      order.setTransmissionFailure(true);
    }
    log.info("VanBDI Order amendment for order with id {} ended", commissionNumber);
  }

  private OrderTransmission getOrderTransmissionSettings(Brand brand) {
    return brandOrderInfoService.getOrderTransmissionSettings(brand.getId())
            .getOrderTransmission();
  }

  private static String getMessageKeyFor(Order order) {
    return new VanBdiOrderId(order.getId()).mapToMessageKey();
  }

  private OrderAmendmentRequest createOrderAmendmentRequestFor(Order order, OrderTransmission brandOrderInfo) {
    OrderMatching orderMatching = brandOrderInfoService.getOrderMatchingSettings(order.getBrand().getId());
    return OrderAmendmentRequest.builder()
                                .afab(createAfabFor(order, brandOrderInfo))
                                .orderConfigurations(createOrderConfigurationsFor(order))
                                .orderContracts(createOrderContractsFor(order, orderMatching))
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


  private static OrderContracts createOrderContractsFor(Order order, OrderMatching orderMatching) {
	  LocalDate requestedProductionDateFrom =null;
	  if(isNull(orderMatching) || isNull(orderMatching.getDeliveryDateAdjust()) || Integer.valueOf(orderMatching.getDeliveryDateAdjust())==0){
		  requestedProductionDateFrom=  order.getRequestedDeliveryDateFrom();
	  }else {
		   requestedProductionDateFrom = VanBdiRequestedDeliveryDateCalculator
			        .create(orderMatching.getOrderShift(), Integer.valueOf(orderMatching.getDeliveryDateAdjust()))
			        .mapRequestedDeliveryDate(order);
	  }  
  
    return OrderContracts.builder()
                         .requestedProductionDateFrom(requestedProductionDateFrom.toString())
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
                                 .map(OrderVanBdiAmendmentServiceImpl::map)
                                 .toList();
  }


  private static OrderConfigEquipment map(
      VehicleConfigurationEquipmentDto vehicleConfigurationEquipmentDto) {
    return OrderConfigEquipment.builder()
                               .code(vehicleConfigurationEquipmentDto.getCode())
                               .codeType(vehicleConfigurationEquipmentDto.getCodeType())
                               .build();
  }

  private Afab createAfabFor(Order order, OrderTransmission brandOrderInfo) {
    Brand brand = order.getBrand();
    String formattedCreationDate = getFormattedCreationDate(order);
    return Afab
        .builder()
        .orderIntakeDateProductive(formattedCreationDate)
        .orderCreationDate(formattedCreationDate)
        .versionNumber(versionService.getVersionNumber(order))
        .commissionNumber(order.getNumber())
        .tOSKey(order.getTosKey())
        .customerNumber(brand.getCustomerNumber())
        .customerModelName(getCustomerModelName(order, brandOrderInfo))
        .consumingMarket(OrderMapper.INSTANCE.mapMarket(order.getConsumingMarket()))
        .totalBodymountingWeight(String.valueOf(order.getDeltaWeight()
                                                     .intValue()))
        .stockVehicleFlag(getStockCode(brandOrderInfo!=null? brandOrderInfo.getStockCode() :null))
		.orderConfirmationFlag(OrderConfirmationUtils.isOrderConfirmationEnabled(order) ? ORDER_CONFIRMATION_FLAG : null)
        .build();
  }



private static List<CustomerData> mapCustomerData(Order order, OrderTransmission brandOrderInfo) {
    return List.of(
        createCustomerDataFor(brandOrderInfo!=null ? brandOrderInfo.getCompanyName():null),
        createCustomerDataFor(order.getExternalOrderId()),
        createCustomerDataFor(getCustomerModelName(order, brandOrderInfo))
    );
  }

  private static CustomerData createCustomerDataFor(String name) {
    return CustomerData.builder()
                       .name(name)
                       .build();
  }


  private static String getFormattedCreationDate(Order order) {
    return YYYY_MM_DD_DATE_TIME_FORMATTER.format(order.getCreatedDate());
  }

	private static String getCustomerModelName(Order order, OrderTransmission brandOrderInfo) {
		if (nonNull(brandOrderInfo)) {
			return brandOrderInfo.getIsPortfolioModelName() ? order.getCustomerModelName() : null;
		}
		return null;
	}

  private static String getStockCode(CommercialInfo commercialInfo) {
    return Objects.nonNull(commercialInfo) ? commercialInfo.getStockCode() : null;
  }

}
