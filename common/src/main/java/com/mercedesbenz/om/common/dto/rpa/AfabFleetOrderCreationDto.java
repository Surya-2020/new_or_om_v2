package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AfabFleetOrderCreationDto implements AfabOrderCreation {

  private static final String MERCEDES_SPECIFIC_COLOR_PREFIX = "MB ";
  private static final int FIRST_DAY_OF_MONTH = 1;
  private static final int ONE_MONTH = 1;
  private static final int OPTION_CODE_LENGTH = 3;

  private Long id;
  private String commissionNumber;
  private String validFrom;
  private String customerNumber;
  private String externalOrderId;
  private String requestedDeliveryDate;
  private String baumuster;
  private String countryOfOperation;
  private Integer deltaWeight;
  private String colorCode;
  private List<String> optionCodes;
  private List<String> customerOptionCodes;
  private String transportOrt;
  private String deliveryAddressPlace;
  private String stockCode;
  private String volumeDiscountNo;

  public static AfabFleetOrderCreationDto map(final Order order) {

    var options = order.getVehicleConfiguration()
                       .getVehicleConfigurationEquipments();

    final Brand brand = order.getBrand();
    final DeliveryLocation deliveryLocation = order.getDeliveryLocation();
    return AfabFleetOrderCreationDto
        .builder()
        .id(order.getId())
        .commissionNumber(order.getNumber())
        .validFrom(getFormattedValidFromFor(order))
        .customerNumber(brand.getCustomerNumber())
        .externalOrderId(order.getExternalOrderId())
        .requestedDeliveryDate(getRequestedDeliveryDateTo(order))
        .baumuster(order.getBaumuster())
        .countryOfOperation(mapCountryOfOperation(order))
        .deltaWeight(order.getDeltaWeight()
                          .intValue())
        .colorCode(OptionPicker.filterColorCode(options))
        .optionCodes(OptionPicker.filterOptionCodes(options))
        .customerOptionCodes(OptionPicker.filterCustomerOptionCodes(options))
        .transportOrt(order.getTosKey())
        .deliveryAddressPlace(deliveryLocation.getName())
        .volumeDiscountNo(brand.getQuantityDiscountNumber())
        .build();
  }

  private static String mapCountryOfOperation(Order order) {
    return OrderMapper.INSTANCE.mapMarket(order.getConsumingMarket());
  }


  private static String getRequestedDeliveryDateTo(Order order) {
    return DD_MM_YYYY_DTF.format(order.getRequestedDeliveryDateTo());
  }


  private static String getFormattedValidFromFor(Order order) {
    return DD_MM_YYYY_DTF.format(order.getCreatedDate());
  }

  @Override
  public void validate(AfabInputValidator<AfabOrderCreation> validation) {
    validation.validate(this);
  }

  @Override
  public Map<String, Object> convert(Function<AfabOrderCreation, Map<String, Object>> converter) {
    return converter.apply(this);
  }
}
