package com.mercedesbenz.om.dc.replication;

import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE_AFAB;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.vandc.TransportCostData;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.mapper.OrderMapper;
import com.mercedesbenz.om.common.service.DcReplicationObtainedOptions;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class VanDcReplicationHelper implements DcReplicationObtainedOptions {

  private static final OrderMapper ORDER_MAPPER = OrderMapper.INSTANCE;
  private static final DateTimeFormatter VANDC_DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern("yyyy-MM-dd");
  private static final List<String> TRANSPORT_CODE_TYPES = List.of("70", "72");
  private static final String WHITE_SPACES_REGX = "\\s+";
  private static final String OK_DCB_LEASING_STATE = "OK";
  private static final String COMMA = ",";
  private static final String DOT = ".";
  private static final String ZERO_DAY = "00";
  private static final String FIRST_DAY_OF_MONTH = "01";
  private static final int DATE_BEGIN_INDEX = 0;
  private static final int DATE_CORRECT_PART_END_INDEX = 8;
  private static final int GERMANY_MARKET_RANGE = 513;
  private static final double DEFAULT_NET_ORDER_VALUE = 0d;
  private static final String PAINTS_SEPARATOR = ";";
  private static final String WHITE_SPACES_REGEX = "\\s+";

  final VanDCDataDto vanDCData;

  public static VanDcReplicationHelper create(VanDCDataDto vanDCData) {
    return new VanDcReplicationHelper(vanDCData);
  }

  private static String replaceDecimalSeparator(String s) {
    return s.replace(COMMA, DOT);
  }

  private static String removeWhiteSpaces(String string) {
    return string.replaceAll(WHITE_SPACES_REGX, StringUtils.EMPTY);
  }

  private static boolean isTransportCode(TransportCostData t) {
    return TRANSPORT_CODE_TYPES.contains(t.getNettoCostType());
  }

  protected static LocalDate mapToLocalDate(String input) {

    if (StringUtils.isNotBlank(input)) {
      if (input.endsWith(ZERO_DAY)) {
        input = transformDateStartingFromZeroDay(input);
      }
      return LocalDate.parse(input, VANDC_DATE_TIME_FORMATTER);
    }
    return null;
  }

  private static String transformDateStartingFromZeroDay(String input) {
    return input.substring(DATE_BEGIN_INDEX, DATE_CORRECT_PART_END_INDEX) + FIRST_DAY_OF_MONTH;
  }

  public String getTOSKey() {
    return vanDCData.getTosKey();
  }

  public String getVin() {
    return vanDCData.getVin();
  }

  public LocalDate getProductionCompleteDate() {
    return mapToLocalDate(vanDCData.getProductionCompleteDate());
  }

  public LocalDate getConfirmedProductionDate() {
    return mapToLocalDate(vanDCData.getConfirmedProductionDate());
  }

  public LocalDate getNotAmendable() {
    return mapToLocalDate(vanDCData.getNotAmendable());
  }

  public LocalDate getFactoryDeliveryStartDate() {
    return mapToLocalDate(vanDCData.getFactoryDeliveryStartDate());
  }

  public LocalDate getTotalDeliveredInProvisioningWorkingDay() {
    return mapToLocalDate(vanDCData.getTotalDeliveredInProvisioningWorkingDay());
  }
  
  public LocalDate getActualInvoiceDate() {
    return mapToLocalDate(vanDCData.getActualInvoiceDate());
  }

  public Collection<OrderConfigEquipment> getOrderConfigEquipments() {
    return emptyIfNull(vanDCData.getOrderConfigEquipments());
  }

  public String getPlantID() {
    return vanDCData.getPlantID();
  }

  public String getConsumingMarket() {
    String consumingMarket = mapConsumingMarket(vanDCData.getAssignmentCountry());
    log.info("VandDc replication consuming market={} extraction for commission number={}",
        consumingMarket, getCommissionNumber());
    return consumingMarket;
  }

  static String mapConsumingMarket(String market) {
    return StringUtils.isEmpty(market)
        || DE_MARKET_CODE_AFAB.equals(market)
        || isGermanyMarket(market)
        ? DE_MARKET_CODE : market;
  }

  static boolean isGermanyMarket(String market) {
    try {
      return Integer.parseInt(market) < GERMANY_MARKET_RANGE;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  public LocalDate getDeliveryPeriod() {
    return mapToLocalDate(vanDCData.getDeliveryPeriod());
  }

  public String getVehicleRegDocumentNo() {
    return vanDCData.getVehicleRegDocumentNo();
  }

  public String getProductionNumber() {
    CharSequence productionNumber = vanDCData.getProductionNumber();
    return Objects.nonNull(productionNumber) ? productionNumber.toString() : null;
  }

  public String getInvoiceNo() {
    return vanDCData.getInvoiceNo();
  }

  public LocalDate getVehicleRegDocumentSentDate() {
    return mapToLocalDate(vanDCData.getVehicleRegDocumentSentDate());
  }

  public LocalDate getPdi() {
    return mapToLocalDate(vanDCData.getTakeoverDate());
  }


  public Optional<LocalDate> getVehicleProductionStartDate() {
    return StringUtils.isNotEmpty(vanDCData.getProductionNumber())
        ? Optional.of(LocalDate.now())
        : Optional.empty();
  }

  public Double getDeltaWeight() {
    return ORDER_MAPPER.parseWeightToDouble(vanDCData.getTotalBodymountingWeight());
  }

  public Double getNetOrderValue() {
    String orderValueExTax = vanDCData.getOrderValueExTax();
    return StringUtils.isNotBlank(orderValueExTax)
        ? Double.parseDouble(orderValueExTax)
        : DEFAULT_NET_ORDER_VALUE;
  }

  public Double getTransportCostData() {
    return emptyIfNull(vanDCData.getTransportCostData())
        .stream()
        .filter(VanDcReplicationHelper::isTransportCode)
        .map(TransportCostData::getNettoCost)
        .map(VanDcReplicationHelper::removeWhiteSpaces)
        .map(VanDcReplicationHelper::replaceDecimalSeparator)
        .mapToDouble(Double::parseDouble)
        .sum();

  }

  public Optional<String> getBankStatusFinal() {
    return OK_DCB_LEASING_STATE.equalsIgnoreCase(vanDCData.getDcbLeasingState())
        ? Optional.of(ORDER_MAPPER.formatDate(LocalDate.now()))
        : Optional.empty();
  }


  public DeliveryLocation getDeliveryLocation(
      Function<VanDCDataDto, DeliveryLocation> deliveryLocationProvider) {
    return deliveryLocationProvider.apply(vanDCData);
  }

  @Override
  public List<String> getOptionCodes() {
    return new ArrayList<>(getOrderConfigEquipments()
        .stream()
        .map(OrderConfigEquipment::getCode)
        .filter(StringUtils::isNotBlank)
        .toList());
  }

  @Override
  public Optional<String> getColor() {
    log.info("VandDc replication color extraction for commission number: {}",
        getCommissionNumber());
    return Optional.ofNullable(vanDCData.getPaint())
                   .map(VanDcReplicationHelper::extractColorFrom);
  }

  public String getSource() {
    return vanDCData.getSource();
  }

  String getCommissionNumber() {
    return vanDCData.getCommissionNumber();
  }

  private static String extractColorFrom(String paint) {
    String color = StringUtils.substringBefore(paint, PAINTS_SEPARATOR)
                              .replaceAll(WHITE_SPACES_REGEX, StringUtils.EMPTY);
    log.info("Color {} is added to the options, extracted from {}", color, paint);
    return color;
  }

  public String getVersionNumber() {
    return vanDCData.getVersionNumber();
  }

  public String getModelYear() {
		 return vanDCData.getAfab().getModelYear();
	  }
}
