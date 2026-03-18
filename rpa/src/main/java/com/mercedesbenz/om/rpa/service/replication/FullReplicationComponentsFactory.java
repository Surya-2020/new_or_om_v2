package com.mercedesbenz.om.rpa.service.replication;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER_PREFIX_LEN;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.RPA_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static io.micrometer.common.util.StringUtils.isNotEmpty;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.DeliveryLocationService;
import com.mercedesbenz.om.common.service.OrderOptionsUpdateService;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.ManagerProvider;
import com.mercedesbenz.om.rpa.script.Script;
import com.mercedesbenz.om.rpa.script.ScriptFactory;
import com.mercedesbenz.om.rpa.service.AfabInput;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.service.PostProcessingTask;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FullReplicationComponentsFactory implements OrderReplicationComponentsFactory {

  private static final Locale DE_LOCALE = new Locale("de", "DE");
  private final ManagerProvider managerProvider;
  private final DeliveryLocationService deliveryLocationService;
  private final OrderService orderService;
  private final OrderOptionsUpdateService orderOptionsUpdateService;

  @Override
  public BaseManager createManager(OrderTask orderTask) {
    return managerProvider.getReplicationManagerFor(orderTask);
  }

  @Override
  public Script<AfabDataReplicationDto> createScript() {
    return ScriptFactory.getFullReplicationScript();
  }

  @Override
  public PostProcessingTask createOrderStatusUpdate() {
    return (Order order, RpaResult result) -> {
      Optional.ofNullable(result)
              .ifPresent(rpaResult -> {
                Order replicatedOrder = replicate(order, (AfabDataReplicationDto) result);
                result.update(replicatedOrder);
              });
      orderService.setStatusAndSave(order);
    };
  }


  @Override
  public AfabInput createInput(Order order) {
    String commissionNumber = order.getNumber();
    return AfabInput.builder()
                    .inputData(Map.of("commissionNumber", commissionNumber))
                    .commissionNumber(commissionNumber)
                    .build();
  }

  @SneakyThrows
  private Order replicate(Order order, AfabDataReplicationDto retrievedData) {
    try {
      Optional.ofNullable(order.getDeliveryDateQuota())
              .ifPresent(order::setOldDeliveryDateQuota);
      OrderMapper.INSTANCE.enrichOrder(retrievedData, order);
      setPlannedDeliveryDateInclLeadTime(order, retrievedData);

      /* OR-6681 to prevent new entries of delivery location during replication
      order.setDeliveryLocation(getDeliveryLocation(order, retrievedData)); */

      if (isProductionStartable(order, retrievedData)) {
        order.setVehicleProductionStartDate(LocalDate.now());
      }
      order.setTransportationCost(mapRetrievedTransportationCost(retrievedData));
      order.setLastModifiedBy(RPA_NAME);
      orderOptionsUpdateService.updateOptions(order, retrievedData);

    } catch (Exception e) {
      log.error(
          "{} Something went wrong when enriching the order with retrieved data. Error: {}",
          order.getNumber(), e.getMessage());
      return order;
    }

    return order;
  }

  private DeliveryLocation getDeliveryLocation(Order order, AfabDataReplicationDto retrievedData) {
    var tosKey = Optional.ofNullable(retrievedData.getTransportOrt())
                         .orElse(BLANK);
    var baumusterPrefix = getBaumusterPrefix(order);

    var brand = order.getBrand();
    var maybeDeliveryLocation = deliveryLocationService
        .findLatestByTosKeyAndBrandAndBaumusterPrefix(tosKey, baumusterPrefix, brand.getId());
    return maybeDeliveryLocation.orElseGet(
        () -> deliveryLocationService.create(DeliveryLocation
            .builder()
            .baumuster(baumusterPrefix)
            .tosKey(tosKey)
            .name(Optional.ofNullable(retrievedData.getOrt())
                          .orElse(BLANK))
            .active(ACTIVE)
            .brand(brand)
            .build()));
  }

  private static String getBaumusterPrefix(Order order) {
    String baumuster = order.getBaumuster();
    return baumuster.isEmpty()
        ? BLANK
        : baumuster.substring(0, BAUMUSTER_PREFIX_LEN);
  }


  private static boolean isProductionStartable(Order order, AfabDataReplicationDto retrievedData) {
    String productionNumber = retrievedData.getProduktionsNummer();
    return Optional.ofNullable(productionNumber)
                   .isPresent()
        && !productionNumber.isEmpty()
        && Optional.ofNullable(order.getVehicleProductionStartDate())
                   .isEmpty();
  }


  private static void setPlannedDeliveryDateInclLeadTime(Order order,
      AfabDataReplicationDto retrievedData) {
    Integer planDeliveryLeadTimeWeek = order.getBrand()
                                            .getPlanDeliveryLeadTimeWeek();
    if (nonNull(planDeliveryLeadTimeWeek)
        && doesWeekNumberGreaterThanZero(planDeliveryLeadTimeWeek)) {
      String gltBatErr = retrievedData.getGltBatErr();
      if (isNotEmpty(gltBatErr)) {
        LocalDate plannedDeliveryDateInclLeadTime = OrderMapper.INSTANCE
            .stringToLocalDate(gltBatErr)
            .plusWeeks(planDeliveryLeadTimeWeek);
        order.setPlannedDeliveryDateInclLeadtime(plannedDeliveryDateInclLeadTime);
      }
    }
  }

  private static boolean doesWeekNumberGreaterThanZero(Integer planDeliveryLeadTimeWeek) {
    return planDeliveryLeadTimeWeek > 0;
  }

  private double mapRetrievedTransportationCost(AfabDataReplicationDto retrievedData) {
    return parseDouble(retrievedData.getTransportversicherung())
        + parseDouble(retrievedData.getUberfhhrungskostenAbh());
  }


  @SneakyThrows
  private Double parseDouble(String input) {
    return StringUtils.isNotBlank(input)
        ? NumberFormat.getNumberInstance(DE_LOCALE)
                      .parse(input)
                      .doubleValue()
        : ZERO;
  }

  @Override
  public boolean isFor(OrderTask orderTask) {
    return orderTask.isFullReplicationTask();
  }
}
