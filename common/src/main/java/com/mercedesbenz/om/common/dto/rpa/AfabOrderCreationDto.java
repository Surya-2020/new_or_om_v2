package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.A3;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;
import static com.mercedesbenz.om.common.util.OmConstants.S01R;
import static com.mercedesbenz.om.common.util.OmConstants.S02R;
import static com.mercedesbenz.om.common.util.OmConstants.S02R_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.enumeration.RangeEnum;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.util.OmConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@Data
@Builder
public class AfabOrderCreationDto implements AfabOrderCreation {

  private static final String MERCEDES_SPECIFIC_COLOR_PREFIX = "MB ";
  private Long id;
  private String commissionNumber;
  private String validFrom;
  private String customerNumber;
  private String requestedDeliveryDateFrom;
  private String requestedDeliveryDateTo;
  private String ltGw;
  private String ltSoll;
  private String baumuster;
  private String colorCode;
  private List<String> optionCodes;
  private List<String> customerOptionCodes;
  private String transportOrt;
  private String guArt;
  private String s01RPrice;
  private String endablieferungskontrolle;
  private String guArtUmfangSecond;
  private String s02RPrice;
  private String rechnungsTextFirst;
  private String rechnungsTextSecond;
  private String lieferKzUb;
  private String lieferKzFb;
  private String finanzierung;
  private String aufbauartOne;
  private String aufbauartTwo;
  private String netto;
  private String lagerKz;
  private Boolean hasLegacyCodeTypeNine;
  private String externalOrderId;
  private String aggressiveDelete;

  public static AfabOrderCreationDto mapRentalFromOrder(Order order, MasterData portfolio) {
    var options = order.getVehicleConfiguration()
                       .getVehicleConfigurationEquipments();
    Brand brand = order.getBrand();
    DeliveryLocation deliveryLocation = order.getDeliveryLocation();
    return AfabOrderCreationDto
        .builder()
        .id(order.getId())
        .commissionNumber(order.getNumber())
        .customerNumber(brand.getCustomerNumber())
        .requestedDeliveryDateFrom(mapRequestedDeliveryDateFrom(order, portfolio))
        .requestedDeliveryDateTo(mapRequestedDeliveryDateTo(order, portfolio))
        .ltGw(mapLtFields(order, portfolio))
        .ltSoll(mapLtFields(order, portfolio))
        .baumuster(order.getBaumuster())
        .colorCode(filterColorCode(options))
        .optionCodes(OptionPicker.filterOptionCodes(options))
        .customerOptionCodes(OptionPicker.filterCustomerOptionCodes(options))
        .transportOrt(deliveryLocation.getTosKey())
        .s01RPrice(findOptionPrice(options, S01R))
        .s02RPrice(findOptionPrice(options, S02R))
        .netto(toAfabPriceFormat(order.getNetVehiclePrice()))
        .lagerKz(getLagerKz(options))
        .externalOrderId(order.getExternalOrderId())
        .hasLegacyCodeTypeNine(hasLegacyCodeTypeNine(options))
        .build();
  }

  private static String mapRequestedDeliveryDateFrom(Order order, MasterData portfolio) {
    return formatDate(order.getRequestedDeliveryDateFrom().withDayOfMonth(1));
  }

  private static String mapRequestedDeliveryDateTo(Order order, MasterData portfolio) {
    return formatDate(order.getRequestedDeliveryDateFrom().with(TemporalAdjusters.lastDayOfMonth()));
  }

  private static String mapLtFields(Order order, MasterData portfolio) {
    if(portfolio.getRange().equals(RangeEnum.VS30.getName()))
      return formatDate(order.getRequestedDeliveryDateFrom().withDayOfMonth(1));
    else
      return formatDate(order.getRequestedDeliveryDateFrom().minusMonths(1).withDayOfMonth(1));
  }

  //Not in use anymore, implemented for OR-8488
  private static String mapRequestedDeliveryDateFrom(Order order, List<Integer> applicableMonths) {
    LocalDate now = LocalDate.now();
    LocalDate orderRequestedDeliveryDateFrom = order.getRequestedDeliveryDateFrom();
    if(fourWeekShiftEnabled(order, applicableMonths))
      return formatDate(orderRequestedDeliveryDateFrom.withDayOfMonth(1).plusMonths(1));
    Period between = Period.between(now.withDayOfMonth(1),
        orderRequestedDeliveryDateFrom
            .withDayOfMonth(1));
    return between.getMonths() <= 1
        ? formatDate(now)
        : formatDate(orderRequestedDeliveryDateFrom
            .minusMonths(1)
            .withDayOfMonth(1));
  }

  //Not in use anymore, implemented for OR-8488
  private static String mapRequestedDeliveryDateTo(Order order, List<Integer> applicableMonths) {
    if(fourWeekShiftEnabled(order, applicableMonths))
      return formatDate(order.getRequestedDeliveryDateTo().with(TemporalAdjusters.lastDayOfMonth()).plusMonths(1));
    return formatDate(order.getRequestedDeliveryDateTo().with(TemporalAdjusters.lastDayOfMonth()).minusMonths(1));
  }

  private static boolean fourWeekShiftEnabled(Order order, List<Integer> applicableMonths){
    return Objects.nonNull(applicableMonths) &&
            applicableMonths.contains(order.getRequestedDeliveryDateFrom().getMonth().getValue());
  }

  private static String formatDate(LocalDate now) {
    return DD_MM_YYYY_DTF.format(now);
  }

  private static boolean hasLegacyCodeTypeNine(List<VehicleConfigurationEquipmentDto> options) {
    return options.stream()
                  .anyMatch(AfabOrderCreationDto::isLegacyCodeTypeNine);
  }

  private static boolean isLegacyCodeTypeNine(VehicleConfigurationEquipmentDto o) {
    return LEGACY_CODE_TYPE_NINE.equals(o.getLegacyCodeType());
  }

  private static String toAfabPriceFormat(BigDecimal price) {
    return toAfabPriceFormat(price.doubleValue());
  }

  private static String toAfabPriceFormat(Double price) {

    return price.toString()
                .replace(".", ",");
  }

  private static String getLagerKz(List<VehicleConfigurationEquipmentDto> options) {
    return hasLegacyCodeTypeNine(options)
        ? A3
        : BLANK;
  }

  private static String findOptionPrice(List<VehicleConfigurationEquipmentDto> options,
      String codeName) {
    var price = options.stream()
                       .filter(o -> codeName.equals(o.getCode()))
                       .findAny()
                       .map(VehicleConfigurationEquipmentDto::getPriceInformation)
                       .map(PriceInformationDto::getNetPrice)
                       .orElse(ZERO);
    return toAfabPriceFormat(price);
  }

  private static String filterColorCode(List<VehicleConfigurationEquipmentDto> options) {
    String colorCode = getColorCode(options);
    return colorCode.startsWith(MERCEDES_SPECIFIC_COLOR_PREFIX)
        ? colorCode.substring(MERCEDES_SPECIFIC_COLOR_PREFIX.length())
        : colorCode;
  }

  private static String getColorCode(List<VehicleConfigurationEquipmentDto> options) {
    return CollectionUtils.emptyIfNull(options)
                          .stream()
                          .filter(e -> COLOUR_CODE_TYPE.equals(e.getCodeType()))
                          .findFirst()
                          .map(VehicleConfigurationEquipmentDto::getCode)
                          .orElse(BLANK);
  }


  public AfabOrderCreationDto setConstantValues() {
    this.rechnungsTextFirst = OmConstants.RECHNUNGS_TEXT_FIRST;
    this.rechnungsTextSecond = OmConstants.RECHNUNGS_TEXT_SECOND;
    this.lieferKzUb = OmConstants.UB;
    this.lieferKzFb = OmConstants.FB;
    this.finanzierung = OmConstants.FINANCING_KU;
    this.aufbauartOne = OmConstants.ONE;
    this.aufbauartTwo = OmConstants.TWO;
    this.endablieferungskontrolle = OmConstants.ENDAUSLIEFERUNGSKONTROLLE;
    this.guArtUmfangSecond = OmConstants.N2;
    this.guArt = OmConstants.N2;
    this.aggressiveDelete = "AGGRESSIVE_DELETE";
    return this;
  }

  public AfabOrderCreationDto setValidFrom(String date) {
    this.validFrom = date;
    return this;
  }

  public AfabOrderCreationDto validate(List<VehicleConfigurationEquipmentDto> options,
      List<FrameContract> frameContracts) {
    var mandatoryFields = new ArrayList<String>();

    if (StringUtils.isBlank(this.getCommissionNumber())) {
      mandatoryFields.add(OmConstants.COMMISSION_NUMBER);
    }
    if (StringUtils.isBlank(this.getCustomerNumber())) {
      mandatoryFields.add(OmConstants.CUSTOMER_NUMBER);
    }
    if (StringUtils.isBlank(this.getBaumuster())) {
      mandatoryFields.add(OmConstants.BAUMUSTER);
    }
    if (StringUtils.isBlank(this.getTransportOrt())) {
      mandatoryFields.add(OmConstants.TRANSPORT_ORT);
    }
    if (StringUtils.isBlank(this.getS01RPrice())) {
      mandatoryFields.add(OmConstants.S01R_PRICE);
    }
    if (StringUtils.isBlank(this.getNetto())) {
      mandatoryFields.add(OmConstants.NET_VEHICLE_PRICE);
    }
    if (Objects.isNull(this.getOptionCodes())) {
      mandatoryFields.add(OmConstants.OPTION_CODES);
    }
    if (StringUtils.isBlank(this.getColorCode()) || options
                                                        .stream()
                                                        .filter(e -> COLOUR_CODE_TYPE.equals(
                                                            e.getCodeType()))
                                                        .toList()
                                                        .size() != 1) {
      mandatoryFields.add(OmConstants.COLOR_CODE);
    }

    if (hasLegacyCodeTypeNine(options) && StringUtils.isBlank(this.getS02RPrice())) {
      mandatoryFields.add(S02R_PRICE);
    }

    if (Objects.isNull(frameContracts) || frameContracts.size() != 1) {
      mandatoryFields.add(OmConstants.FRAME_CONTRACT);
    }

    if (!mandatoryFields.isEmpty()) {
      throw new DataValidationException(String.join(OmConstants.COMMA, mandatoryFields));
    }
    return this;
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
