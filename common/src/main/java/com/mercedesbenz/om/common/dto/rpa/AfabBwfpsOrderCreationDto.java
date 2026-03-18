package com.mercedesbenz.om.common.dto.rpa;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.util.OmConstants;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

@Slf4j
@Data
@Builder
public class AfabBwfpsOrderCreationDto implements AfabOrderCreation {

  private static final String MERCEDES_SPECIFIC_COLOR_PREFIX = "MB ";
  private static final String AUFBAUART_ABH = "2";
  private static final String TEXTE_OHNE_PREISE = "AUS01";
  private static final String AUFBART_NON_ABH = "1";

  private Long id;
  private String commissionNumber;
  private String validFrom;
  private String customerNumber;
  private String requestedDeliveryDateFrom;
  private String requestedDeliveryDateTo;
  private String baumuster;
  private String nst;
  private String colorCode;
  private List<String> optionCodes;
  private List<String> customerOptionCodes;
  private String transportOrt;
  private String finanzierung;
  private String aufbauart;
  private String uberfuhrungskosten;
  private String netto;
  private String belnr;
  private String externalVehicleNumber;
  private String aufbauartABH;
  private String texteOhnePreise;
  private boolean isLeasing;

  public static AfabBwfpsOrderCreationDto mapFrom(Order order) {
    List<VehicleConfigurationEquipmentDto> options = order.getVehicleConfiguration()
                                                          .getVehicleConfigurationEquipments();
    Brand brand = order.getBrand();
    DeliveryLocation deliveryLocation = order.getDeliveryLocation();
    return AfabBwfpsOrderCreationDto
        .builder()
        .id(order.getId())
        .commissionNumber(order.getNumber())
        .customerNumber(brand.getCustomerNumber())
        .requestedDeliveryDateFrom(formatDate(order.getRequestedDeliveryDateFrom()))
        .requestedDeliveryDateTo(formatDate(order.getRequestedDeliveryDateTo()))
        .baumuster(order.getBaumuster())
        .nst(order.getNst())
        .colorCode(findColorCode(options))
        .optionCodes(OptionPicker.filterOptionCodes(options))
        .customerOptionCodes(OptionPicker.filterCustomerOptionCodes(options))
        .transportOrt(deliveryLocation.getTosKey())
        .finanzierung(getFinanzierung(order))
        .netto(toAfabPriceFormat(NetPriceCalculator.calculateAndFormatBwfpsPrice(order)))
        .belnr(String.valueOf(order.getBelnr()))
        .externalVehicleNumber(order.getExternalOrderId())
        .aufbauartABH(AUFBAUART_ABH)
        .texteOhnePreise(TEXTE_OHNE_PREISE)
        .isLeasing(Boolean.TRUE.equals(order.getIsLeasing()))
        .aufbauart(AUFBART_NON_ABH)
        .uberfuhrungskosten(mapUberfuhrungskosten(options))
        .build();
  }

  public AfabBwfpsOrderCreationDto setValidFrom(String date) {
    this.validFrom = date;
    return this;
  }

  private static String mapUberfuhrungskosten(List<VehicleConfigurationEquipmentDto> options) {
    double costs = options
        .stream()
        .filter(AfabBwfpsOrderCreationDto::isLegacyCodeTyeNine)
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .map(PriceInformationDto::getNetPrice)
        .mapToDouble(Double::doubleValue)
        .sum();
    return toAfabPriceFormat(costs);
  }

  private static Boolean isLegacyCodeTyeNine(VehicleConfigurationEquipmentDto e) {
    return LEGACY_CODE_TYPE_NINE.equals(e.getLegacyCodeType());
  }

  private static String formatDate(LocalDate input) {
    return DD_MM_YYYY_DTF.format(input);
  }

  private static String getFinanzierung(Order order) {
    return Boolean.TRUE.equals(order.getIsLeasing())
        ? OmConstants.FINANCING_CG
        : OmConstants.FINANCING_KU;
  }


  private static String toAfabPriceFormat(BigDecimal price) {
    return toAfabPriceFormat(price.doubleValue());
  }


  private static String toAfabPriceFormat(Double price) {
    return price.toString()
                .replace(".", ",");
  }

  private static String findColorCode(List<VehicleConfigurationEquipmentDto> options) {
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

  @Override
  public void validate(AfabInputValidator<AfabOrderCreation> validation) {
    validation.validate(this);
  }

  @Override
  public Map<String, Object> convert(Function<AfabOrderCreation, Map<String, Object>> converter) {
    return converter.apply(this);
  }
}
