package com.mercedesbenz.om.dc.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_PREFIX_LEN;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_DC;
import static com.mercedesbenz.om.common.util.OmConstants.SUBPROCESS_REPLICATE;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_ORDER;
import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Plant;
import com.mercedesbenz.om.common.entity.base.Auditable;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.exception.InvalidStatusException;
import com.mercedesbenz.om.common.mapper.VanDCDataMapper;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.service.*;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.common.util.OrderConfirmationUtils;
import com.mercedesbenz.om.dc.replication.ReplicationData;
import com.mercedesbenz.om.dc.replication.VanBdiReplicationHelper;
import com.mercedesbenz.om.dc.replication.VanDcReplicationData;
import com.mercedesbenz.om.dc.replication.VanDcReplicationHelper;
import com.mercedesbenz.om.dc.service.OrderReplicationService;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderReplicationServiceImpl implements OrderReplicationService {

  private static final int START_INDEX = 0;
  private static final String ZERO_PLANT_ID_PREFIX = "0";
  private static final int THREE_DIGIT_PLANT_ID_LENGTH = 3;
  private static final String VANDC_REPLICATION_HINWEIS_VALUE = null;
  private static final String DC_NAME = "DC";

  private final OrderService orderService;
  private final DeliveryLocationService deliveryLocationService;
  private final OrderOptionsUpdateService orderOptionsUpdater;
  private final FailedVandcReplicationService failedVandcReplicationService;
  private final PlantIdMappingService plantIdMappingService;
  private final VanDCDataRepository vanDCDataRepository;
  private final VarService varService;
  private static final double DEFAULT_NET_ORDER_VALUE = 0d;

  private static void closeLogTags() {
    LogUtil.logEnd();
  }

  private static void clearTags() {
    LogUtil.clearTags();
  }

  private static void initializeLogTags(Order order) {
    LogUtil.initializeTags(
        String.valueOf(order.getId()),
        order.getExternalReferenceNumber(),
        order.getBrand()
             .getId(),
        PROCESS_DC,
        SUBPROCESS_REPLICATE,
        TYPE_ORDER
    );
  }

  private static String getSearchedPlantId(String plantID) {
    return plantID.length() == THREE_DIGIT_PLANT_ID_LENGTH
        ? ZERO_PLANT_ID_PREFIX + plantID
        : plantID;
  }

  private static String mapToPrefix(String baumuster) {
    return StringUtils.isEmpty(baumuster)
        ? BLANK
        : baumuster.substring(START_INDEX, BAUMUSTER_PREFIX_LEN);
  }

  @Override
  public Optional<Order> replicate(ReplicationData<?> replicationData) {
    String commissionNumber = replicationData.getCommissionNumber();
    Optional<Order> maybeOrder = orderService
        .getForCommissionNumberActive(commissionNumber);
    maybeOrder.ifPresentOrElse(order -> replicate(replicationData, order),
        () -> log.info("Did not find order with commissionNumber={}", commissionNumber));
    return maybeOrder;
  }

  @Override
  @Transactional
  public void triggerVanDCReplication(long brandId, String commissionNumberFrom,
      String commissionNumberTo) {
    var orders = orderService.findByBrandIdAndInCommissionRange(brandId,
        Long.parseLong(commissionNumberFrom),
        Long.parseLong(commissionNumberTo)
    );
    log.info("{} orders found,", orders.size());

    orders.forEach(order -> vanDCDataRepository
        .findByCommissionNumber(order.getNumber())
        .stream()
        .max(Comparator.comparing(Auditable::getLastModifiedDate))
        .ifPresentOrElse(
            vanDC -> {
              VanDCDataDto dto = VanDCDataMapper.INSTANCE.toDto(vanDC);
              VanDcReplicationData replicationData = VanDcReplicationData.of(dto);
              replicate(replicationData, order);
            },
            () -> log.info("{} not found", order.getNumber()))
    );
  }

  private void replicate(ReplicationData<?> replicationData, Order order) {
    try {
      initializeLogTags(order);
      order.setHinweis(VANDC_REPLICATION_HINWEIS_VALUE);
      if (!order.getCreatedInAfab()) {
        order.setCreatedInAfab(Boolean.TRUE);
        order.setLastModifiedBy(DC_NAME);
        order.setTransferTimestamp(Instant.now());
        orderService.setStatusAndSave(order);
      }
      checkStatus(order);
      var commissionNumber = replicationData.getCommissionNumber();
      log.info("{} Started processing - vanDc replication", commissionNumber);
      replicate(replicationData.getReplicationHelper(), order);
      orderService.setStatusAndSave(order);
      log.info("{} End processing - vanDc replication", commissionNumber);
      closeLogTags();
    } catch (Exception e) {
      var message = e.getMessage();
      log.error("Replication for order with id={} and commissionNumber={} failed. Reason={}",
          order.getId(), order.getNumber(), message);
      log.info("Detailed", e);
      storeFailedReplication(replicationData.getVanDCDataDto(), order.getId(), message);
      log.info("Transaction Rollback started");
      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
      log.info("Transaction Rollback ended");
      clearTags();
    }
  }


private void checkStatus(Order order) {
    OrderStatus status = order.getStatus();
    StatusState state = status.getState();
    if (state.equals(StatusState.NEW_ORDER_REQUEST_RECEIVED)
        || state.equals(StatusState.GC_PENDING)
        || state.equals(StatusState.CREATION_REQUEST_SENT)) {
      throw new InvalidStatusException(order.getNumber());
    }
  }

  private <T extends VanDcReplicationHelper> void replicate(T replicationHelper, Order order) {
	 var isOrderConfirmationEnabled= OrderConfirmationUtils.isOrderConfirmationEnabled(order);
	  
    Optional.ofNullable(order.getDeliveryDateQuota())
            .ifPresent(order::setOldDeliveryDateQuota);
	if (isOrderConfirmationEnabled && hasTosKeyChanged(order, replicationHelper.getTOSKey())) {
		log.info("The order with CommissionNumber {} is eligible for AOC trigger as TosKey changed",order.getNumber());
		order.setIsAOCTriggerEligible(true);
	}
    order.setTosKey(replicationHelper.getTOSKey());
    /* OR-6681 to prevent new entries of delivery location during replication
       order.setDeliveryLocation(replicationHelper.getDeliveryLocation(
       (VanDCDataDto v) -> provideDeliveryLocationFor(v, order.getBrand(), order.getBaumuster()))); */
    if (isBankStatusEmpty(order)) {
      replicationHelper.getBankStatusFinal()
                       .ifPresent(order::setBankStatusFinal);
    }
    order.setVin(replicationHelper.getVin());
    order.setCalculatedProductionDateTo(replicationHelper.getConfirmedProductionDate());
    order.setVehicleProductionEndDate(replicationHelper.getProductionCompleteDate());
    order.setChangeabilityDate(replicationHelper.getNotAmendable());
    order.setVehicleDispatchDate(replicationHelper.getFactoryDeliveryStartDate());
    order.setPlannedDeliveryDate(replicationHelper.getTotalDeliveredInProvisioningWorkingDay());
    order.setInvoiceDate(replicationHelper.getActualInvoiceDate());
    orderOptionsUpdater.updateOptions(order, replicationHelper);
    if (isVehicleProductionStartDateEmpty(order)) {
      replicationHelper.getVehicleProductionStartDate()
                       .ifPresent(order::setVehicleProductionStartDate);
    }
    var plantID = replicationHelper.getPlantID();
    order.setPlantId(plantID);
    getPlantNameFor(plantID).ifPresent(order::setPlantName);
    order.setDeltaWeight(replicationHelper.getDeltaWeight());
    order.setConsumingMarket(replicationHelper.getConsumingMarket());
	if (replicationHelper instanceof VanBdiReplicationHelper) {
		var currentZoneTime = ZonedDateTime.now(ZoneId.of(BERLIN_TIMEZONE));
		if (checkTimestampWithinTimeline(currentZoneTime.toLocalTime())) {
			log.info("Replication message is within the timeline {} for triggering VAR interface for commissionNumber {}",currentZoneTime.toLocalDateTime(),order.getNumber());;
			var value = varService.prepareRequestAndTriggerVarInterface(order.getNumber());
			log.info("Net order value from VAR {} for commissionNumber {} , current Timestamp {}", value,
					order.getNumber(), currentZoneTime.toLocalDateTime());
			order.setNetOrderValue(value);
			if (nonNull(order.getAmendmentTimestamp()))
				order.setEnablePriceInfo(true);
		}
	}else {
        order.setNetOrderValue(replicationHelper.getNetOrderValue());
    }
    order.setTransportationCost(replicationHelper.getTransportCostData());
    order.setDeliveryDateQuota(replicationHelper.getDeliveryPeriod());
    if (isOrderConfirmationEnabled && hasDeliveryDateChanged(order)) {
		log.info("The order with CommissionNumber {} is eligible for AOC trigger as DeliveryDate changed",order.getNumber());
		order.setIsAOCTriggerEligible(true);
    }
    order.setRegistrationCertificateNumber(replicationHelper.getVehicleRegDocumentNo());
    order.setRegistrationCertificateDispatchDate(replicationHelper.getVehicleRegDocumentSentDate());
    order.setPdi(replicationHelper.getPdi());
    order.setInvoiceNo(replicationHelper.getInvoiceNo());
    order.setProductionNumber(replicationHelper.getProductionNumber());
    orderService.updatePriceDetails(order);
    order.setReplicationTimestamp(Instant.now());
    order.setVersionNumber(replicationHelper.getVersionNumber());
    order.setSource(replicationHelper.getSource());
    order.setModelYear(replicationHelper.getModelYear());
  }

	private boolean hasDeliveryDateChanged(Order order) {
		var oldDeliveryDate = order.getOldDeliveryDateQuota();
		var newDeliveryDate = order.getDeliveryDateQuota();
		return nonNull(oldDeliveryDate) && nonNull(newDeliveryDate)
				&& (oldDeliveryDate.getMonthValue() != newDeliveryDate.getMonthValue()
						|| oldDeliveryDate.getYear() != newDeliveryDate.getYear());
	}
	
	
	private boolean hasTosKeyChanged(Order order, String tosKey) {
		return StringUtils.isNotBlank(tosKey) && StringUtils.isNotBlank(order.getTosKey())
				&& !tosKey.equalsIgnoreCase(order.getTosKey());
	}

private boolean checkTimestampWithinTimeline(LocalTime currentTime) {   
      LocalTime start = LocalTime.of(19, 0); //7pm
      LocalTime end = LocalTime.of(7, 0);   //7am 
      return !currentTime.isBefore(start) || currentTime.isBefore(end);	
}

/*private void updatePriceDetails(Order order) {
    Brand brand = order.getBrand();
    var isUkBrand = brand.isOrganizationLevelUk();
    if (!isUkBrand) {
      var options = order.getVehicleConfiguration()
                         .getVehicleConfigurationEquipments()
                         .stream()
                         .filter(option -> Optional.ofNullable(option.getSelected())
                                                   .orElse(false))
                         .toList();
      var additionalOptionsPrice = calculateAdditionalOptionPrice(options);
      BigDecimal baseVehiclePrice = order.getBaseVehiclePrice();
      var totalVehiclePrice = baseVehiclePrice.doubleValue() + additionalOptionsPrice;
      var baseVehiclePriceDiscount = SalesOrderUtils.calculateBaseVehiclePriceDiscount(options,
          baseVehiclePrice.doubleValue(),
          order.getDiscountBaseVehicle());

      var totalOptionsPriceDiscount = SalesOrderUtils
          .calculateTotalOptionPriceDiscount(options, order.getDiscountEquipment());

      order.setNetVehiclePrice(
          calculateNetVehiclePrice(baseVehiclePriceDiscount, totalOptionsPriceDiscount));
      order.setAdditionalOptionsPrice(PriceUtils.roundToHundredths(additionalOptionsPrice));
      order.setTotalVehiclePrice(PriceUtils.roundToHundredths(totalVehiclePrice));

      if (OmConstants.BWFPS.equals(brand.getName())) {
        order.setBodybuilderWorkCost(order.getAbhRelevant()
            ? orderService.calculateBodybuilderWorkCost(
            options,
            order.getBaumuster(),
            order.getRequestedDeliveryDateFrom())
            : order.getBodybuilderWorkCost());

      }
    }
  }

  private static BigDecimal calculateNetVehiclePrice(double baseVehiclePriceDiscount,
      double totalOptionsPriceDiscount) {
    Double totalVehiclePriceDiscount = SalesOrderUtils
        .calculateTotalVehiclePriceDiscount(baseVehiclePriceDiscount, totalOptionsPriceDiscount);
    return BigDecimal.valueOf(PriceUtils.roundToHundredths(totalVehiclePriceDiscount));
  }*/


  private static boolean isVehicleProductionStartDateEmpty(Order order) {
    return isNull(order.getVehicleProductionStartDate());
  }

  private static boolean isBankStatusEmpty(Order order) {
    return StringUtils.isEmpty(order.getBankStatusFinal());
  }

  private Optional<String> getPlantNameFor(String plantID) {
    return plantIdMappingService.findPlantFor(getSearchedPlantId(plantID))
                                .map(Plant::getName);
  }

  private void storeFailedReplication(VanDCDataDto vanDCData, Long orderId, String message) {
    failedVandcReplicationService.handleMessageProcessingError(vanDCData, orderId, message);
  }

  private DeliveryLocation provideDeliveryLocationFor(VanDCDataDto vanDCData, Brand brand,
      String baumuster) {
    var tosKey = vanDCData.getTosKey();
    var baumusterPrefix = mapToPrefix(baumuster);

    var maybeDeliveryLocation = deliveryLocationService
        .findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey, baumusterPrefix, brand.getId());

    return maybeDeliveryLocation
        .orElseGet(() -> createDeliveryLocationFor(vanDCData, brand, baumusterPrefix));
  }

  private DeliveryLocation createDeliveryLocationFor(VanDCDataDto vanDCData,
      Brand brand, String baumusterPrefix) {
    var deliveryLocation = deliveryLocationService.create(DeliveryLocation
        .builder()
        .baumuster(baumusterPrefix)
        .tosKey(vanDCData.getTosKey())
        .name(vanDCData.getDeliveryLocationName())
        .active(ACTIVE)
        .brand(brand)
        .build());
    log.info("Create deliveryLocation={}", deliveryLocation);
    return deliveryLocation;
  }
}
