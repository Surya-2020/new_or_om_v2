package com.mercedesbenz.om.common.mapper;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.DE_MARKET_CODE_AFAB;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;

import com.mercedesbenz.om.common.dto.ModifiedCodesDto;
import com.mercedesbenz.om.common.dto.OrderDto;
import com.mercedesbenz.om.common.dto.bbc.ContractPartyDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.dto.request.ApiV1OrderRequest;
import com.mercedesbenz.om.common.dto.request.rmh.ApiV1RmhOrderRequest;
import com.mercedesbenz.om.common.dto.response.ApiV1OrderResponse;
import com.mercedesbenz.om.common.dto.response.ApiV1RmhOrderResponse;
import com.mercedesbenz.om.common.dto.response.BaseVehicleOption;
import com.mercedesbenz.om.common.dto.response.DeliveryLocation;
import com.mercedesbenz.om.common.dto.response.OrderData;
import com.mercedesbenz.om.common.dto.response.Price;
import com.mercedesbenz.om.common.dto.response.PriceInformation;
import com.mercedesbenz.om.common.dto.response.RMHData;
import com.mercedesbenz.om.common.dto.response.Status;
import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderAmendmentDto;
import com.mercedesbenz.om.common.dto.rpa.AfabOrderEnhancedAmendmentDto;
import com.mercedesbenz.om.common.order.option.OptionPicker;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.json.VehicleContracts;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.PriceMapper;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.OrderStatusUtils;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class,
    OrderStatusMapper.class,
    OrderOriginatorMapper.class,
    DeliveryLocationMapper.class,
    PriceMapper.class
})
public interface OrderMapper extends Mappable<Order, OrderDto> {

  OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

  @Mapping(target = "request", source = "request")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "originator", source = "originator")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "initConfig", source = "vehicleConfiguration")
  @Mapping(target = "approvedConfig", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  Order toModel(OrderDto source);

  @Mapping(target = "number", source = "orderNumber")
  @Mapping(target = "orderingMarket", source = "orderingMarket", defaultValue = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "consumingMarket", source = "consumingMarket", defaultValue = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "externalReferenceNumber", source = "externalReferenceNumber")
  @Mapping(target = "externalOrderId", source = "externalReferenceNumber")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  @Mapping(target = "comment", source = "comment")
  @Mapping(target = "deltaWeight", source = "deltaWeight", defaultValue = OmConstants.ZERO_WEIGHT)
  @Mapping(target = "isLeasing", source = "vehicleContracts.isLeasing")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "initConfig", source = "vehicleConfiguration")
  @Mapping(target = "approvedConfig", source = "vehicleConfiguration")
  @Mapping(target = "status", expression = "java(defaultOrderStatus())")
  @Mapping(target = "deliveryLocation", ignore = true)
  @Mapping(target = "request", ignore = true)
  Order toModel(ApiV1OrderRequest source);

  @Mapping(target = "orderingMarket", constant = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "consumingMarket", constant = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "status", expression = "java(defaultOrderStatus())")
  @Mapping(target = "request", ignore = true)
  @Mapping(target = "source", ignore = true)
  Order toModel(ApiV1RmhOrderRequest source);

  @Mapping(target = "orderingMarket", constant = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "consumingMarket", constant = OmConstants.DE_MARKET_CODE)
  @Mapping(target = "status", expression = "java(defaultOrderStatus())")
  @Mapping(target = "source", ignore = true)
  Order toModel(ApiV1BwfpsOrderRequest source);

  @Mapping(target = "calculatedCompletionMonth", source = "calculatedProductionDateTo")
  @Mapping(target = "factoryConfirmedNetPrice", source = "netOrderValue")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  @Mapping(target = "orderNumber", source = "number")
  @Mapping(target = "orderOriginator", source = "originator")
  @Mapping(target = "orderStatus", source = "status")
  @Mapping(target = "orderStatus.description", source = "status.externalDescription")
  @Mapping(target = "orderStatus.color", source = "status.externalColor")
  @Mapping(target = "deliveryLocation.locationName", source = "deliveryLocation.name")
  @Mapping(target = "deliveryLocation.tosKey", source = "deliveryLocation.tosKey")
  @Mapping(target = "configurationChange.addedOptions", source = "addedOptions")
  @Mapping(target = "configurationChange.removedOptions", source = "removedOptions")
  @Mapping(target = "portfolioModelName", source = "customerModelName")
  ApiV1OrderResponse toResponse(Order source);

  List<ModifiedCodesDto> toModifiedCodesList(List<VehicleConfigurationEquipmentDto> source);

  default ApiV1RmhOrderResponse toRmhResponse(Order source) {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.YYYY_MM_DD);
    var moyf = DateTimeFormatter.ofPattern(OmConstants.YYYY_MM);

    return ApiV1RmhOrderResponse.builder()
                                .rmhData(RMHData.builder()
                                                .customerNumber(Optional.ofNullable(
                                                                            source.getVehicleContracts())
                                                                        .map(
                                                                            VehicleContracts::getContractParty)
                                                                        .map(
                                                                            ContractPartyDto::getContractPartyId)
                                                                        .orElse(BLANK))
                                                .catalogDeliveryLocations(
                                                    List.of(DeliveryLocation.builder()
                                                                            .deliveryLocationKey(
                                                                                source.getDeliveryLocation()
                                                                                      .getTosKey())
                                                                            .deliveryLocationName(
                                                                                source.getDeliveryLocation()
                                                                                      .getName())
                                                                            .build()))
                                                .build())
                                .orderData(OrderData.builder()
                                                    .orderId(source.getNumber())
                                                    .dataCatalogId(source.getPortfolioId())
                                                    .externalOrderId(
                                                        source.getExternalReferenceNumber())
                                                    .version("1")
                                                    .baumuster(source.getBaumuster())
                                                    .nationalSalesType(source.getNst())
                                                    .customerModelDescription(
                                                        source.getCustomerModelName())
                                                    .salesReferenceName(
                                                        source.getSalesReferenceName())
                                                    .vehicleTypeCode("F28")
                                                    .requestedCustomerDeliveryDateFrom(
                                                        Optional.ofNullable(
                                                                    source.getRequestedDeliveryDateFrom())
                                                                .map(rdt -> rdt.format(dtf))
                                                                .orElse(BLANK))
                                                    .requestedCustomerDeliveryDateTo(
                                                        Optional.ofNullable(
                                                                    source.getRequestedDeliveryDateTo())
                                                                .map(rdt -> rdt.format(dtf))
                                                                .orElse(BLANK))
                                                    .consumingCountry("DE")
                                                    .pricingCountry("DE")
                                                    .baseVehicleOptions(
                                                        source.getVehicleConfiguration()
                                                              .getVehicleConfigurationEquipments()
                                                              .stream()
                                                              .filter(e -> Optional.ofNullable(
                                                                                       e.getRebatable())
                                                                                   .orElse(false))
                                                              .map(e -> BaseVehicleOption.builder()
                                                                                         .baseVehicleOptionsCode(
                                                                                             e.getCodeType()
                                                                                              .concat(
                                                                                                  "-")
                                                                                              .concat(
                                                                                                  e.getCode()))
                                                                                         .baseVehicleOptionsDescription(
                                                                                             e.getName())
                                                                                         .baseVehicleOptionsPrice(
                                                                                             Price.builder()
                                                                                                  .amount(
                                                                                                      Optional.ofNullable(
                                                                                                                  e.getPriceInformation())
                                                                                                              .map(
                                                                                                                  PriceInformationDto::getNetPrice)
                                                                                                              .orElse(
                                                                                                                  0.0))
                                                                                                  .unit(
                                                                                                      Optional.ofNullable(
                                                                                                                  e.getPriceInformation())
                                                                                                              .map(
                                                                                                                  PriceInformationDto::getCurrency)
                                                                                                              .orElse(
                                                                                                                  OmConstants.DEFAULT_CURRENCY))
                                                                                                  .build())
                                                                                         .discountable(
                                                                                             Optional.of(
                                                                                                         e)
                                                                                                     .map(
                                                                                                         o -> Optional.ofNullable(
                                                                                                                          o.getRebatable())
                                                                                                                      .orElse(
                                                                                                                          false))
                                                                                                     .orElse(
                                                                                                         false))
                                                                                         .build())
                                                              .toList())
                                                    .price(PriceInformation.builder()
                                                                           .baseVehiclePrice(
                                                                               Price.builder()
                                                                                    .amount(
                                                                                        Optional.ofNullable(
                                                                                                    source.getBaseVehiclePrice())
                                                                                                .map(
                                                                                                    BigDecimal::doubleValue)
                                                                                                .orElse(
                                                                                                    0.0D))
                                                                                    .unit(
                                                                                        OmConstants.DEFAULT_CURRENCY)
                                                                                    .build())
                                                                           .optionsPriceSum(
                                                                               Price.builder()
                                                                                    .amount(
                                                                                        Optional.ofNullable(
                                                                                                    source.getAdditionalOptionsPrice())
                                                                                                .orElse(
                                                                                                    0.0D))
                                                                                    .unit(
                                                                                        OmConstants.DEFAULT_CURRENCY)
                                                                                    .build())
                                                                           .totalVehiclePrice(
                                                                               Price.builder()
                                                                                    .amount(
                                                                                        Optional.ofNullable(
                                                                                                    source.getTotalVehiclePrice())
                                                                                                .orElse(
                                                                                                    0.0D))
                                                                                    .unit(
                                                                                        OmConstants.DEFAULT_CURRENCY)
                                                                                    .build())
                                                                           .discount(
                                                                               source.getDiscountBaseVehicle())
                                                                           .netPrice(Price.builder()
                                                                                          .amount(
                                                                                              Optional.ofNullable(
                                                                                                          source.getNetVehiclePrice())
                                                                                                      .map(
                                                                                                          BigDecimal::doubleValue)
                                                                                                      .orElse(
                                                                                                          0.0D))
                                                                                          .unit(
                                                                                              OmConstants.DEFAULT_CURRENCY)
                                                                                          .build())
                                                                           .build())
                                                    .status(Status.builder()
                                                                  .id(Optional.ofNullable(
                                                                                  source.getStatus())
                                                                              .map(
                                                                                  OrderStatus::getCode)
                                                                              .orElse(BLANK))
                                                                  .description(Optional.ofNullable(
                                                                                           source.getStatus())
                                                                                       .map(
                                                                                           OrderStatus::getDescription)
                                                                                       .orElse(
                                                                                           BLANK))
                                                                  .build())
                                                    .chassisNo(source.getVin())
                                                    .estimatedDeliveryMonth(Optional.ofNullable(
                                                                                        source.getCalculatedProductionDateTo())
                                                                                    .map(
                                                                                        completionMonth -> completionMonth.plusWeeks(
                                                                                            OmConstants.ONE_WEEK))
                                                                                    .map(
                                                                                        rdt -> rdt.format(
                                                                                            moyf))
                                                                                    .orElse(
                                                                                        OmConstants.BLANK))
                                                    .estimatedDeliveryDate(Optional.ofNullable(
                                                                                       source.getCalculatedProductionDateTo())
                                                                                   .map(
                                                                                       completionMonth -> completionMonth.plusWeeks(
                                                                                           OmConstants.ONE_WEEK))
                                                                                   .map(
                                                                                       rdt -> rdt.format(
                                                                                           dtf))
                                                                                   .orElse(
                                                                                       OmConstants.BLANK))
                                                    .build())
                                .build();
  }

  List<ApiV1RmhOrderResponse> toRmhResponse(List<Order> source);

  @Mapping(target = "request", source = "request")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "originator", source = "originator")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  List<Order> toModel(List<OrderDto> sources);

  @Mapping(target = "request", source = "request")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "originator", source = "originator")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  OrderDto toDto(Order source);

  @Mapping(target = "request", source = "request")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "originator", source = "originator")
  @Mapping(target = "deliveryLocation", source = "deliveryLocation")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  List<OrderDto> toDto(List<Order> sources);

  @Mapping(target = "commissionNumber", source = "number")
  @Mapping(target = "requestedDeliveryDateFrom", source = "requestedDeliveryDateFrom", qualifiedByName = "afabDateFormat")
  @Mapping(target = "orderCreationDate", source = "createdDate", qualifiedByName = "afabDateFormat")
  @Mapping(target = "externalOrderId", source = "externalOrderId")
  @Mapping(target = "customerLegalName", source = "brand.legalName")
  @Mapping(target = "customerNumber", source = "brand.customerNumber")
  @Mapping(target = "tosKey", source = "deliveryLocation.tosKey")
  @Mapping(target = "quantityDiscountNumber", source = "brand.quantityDiscountNumber")
  @Mapping(target = "ort", source = "deliveryLocation.name")
  @Mapping(target = "baumuster", source = "baumuster")
  @Mapping(target = "targetCountry", source = "consumingMarket", qualifiedByName = "targetMarket")
  @Mapping(target = "deltaWeight", source = "deltaWeight", qualifiedByName = "toInt")
  @Mapping(target = "optionCodes", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "optionCodeNames")
  @Mapping(target = "customerOptionCodes", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "customerOptionCodeNames")
  @Mapping(target = "colorCode", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "colorCodeName")
  AfabOrderEnhancedAmendmentDto toAfabOrderEnhancedAmendment(Order source);

  @Mapping(target = "commissionNumber", source = "number")
  @Mapping(target = "customerLegalName", source = "brand.legalName")
  @Mapping(target = "baumuster", source = "baumuster")
  @Mapping(target = "targetCountry", source = "consumingMarket", qualifiedByName = "targetMarket")
  @Mapping(target = "deltaWeight", source = "deltaWeight", qualifiedByName = "toInt")
  @Mapping(target = "optionCodes", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "optionCodeNames")
  @Mapping(target = "customerOptionCodes", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "customerOptionCodeNames")
  @Mapping(target = "colorCode", source = "vehicleConfiguration.vehicleConfigurationEquipments", qualifiedByName = "colorCodeName")
  @Mapping(target = "customerModelName", source = ".", qualifiedByName = "customerModelNameMapper")
  AfabOrderAmendmentDto toAfabOrderAmendment(Order source);

  @Mapping(target = "calculatedCompletionMonth", source = "calculatedProductionDateTo")
  @Mapping(target = "factoryConfirmedNetPrice", source = "netOrderValue")
  @Mapping(target = "vehicleConfiguration", source = "vehicleConfiguration")
  @Mapping(target = "vehicleContracts", source = "vehicleContracts")
  @Mapping(target = "orderNumber", source = "number")
  @Mapping(target = "orderOriginator", source = "originator")
  @Mapping(target = "orderStatus", source = "status")
  @Mapping(target = "orderStatus.description", source = "status.externalDescription")
  @Mapping(target = "orderStatus.color", source = "status.externalColor")
  @Mapping(target = "deliveryLocation.locationName", source = "deliveryLocation.name")
  @Mapping(target = "deliveryLocation.tosKey", source = "deliveryLocation.tosKey")
  @Mapping(target = "configurationChange.addedOptions", source = "addedOptions")
  @Mapping(target = "configurationChange.removedOptions", source = "removedOptions")
  @Mapping(target = "portfolioModelName", source = "customerModelName")
  List<ApiV1OrderResponse> toResponse(List<Order> source);

  @Mapping(target = "calculatedProductionDateTo", source = "fertigstellungstterminErr", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "changeabilityDate", source = "anderbarkeitsdatum", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "vehicleProductionEndDate", source = "fertigIst", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "vehicleDispatchDate", source = "versandAbWerk", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "plannedDeliveryDate", source = "gltBatErr", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "invoiceDate", source = "erstesRechnungsdatum", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "pdi", source = "ubernahmedatum", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "deliveryDateQuota", source = "ltQuote", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "vin", source = "vehicleIdentNr", qualifiedByName = "mapEmptyString")
  @Mapping(target = "netOrderValue", source = "orderValueExcVat", qualifiedByName = "parsePrice")
  @Mapping(target = "plantName", source = "produktionswerkName", qualifiedByName = "mapEmptyString")
  @Mapping(target = "plantId", source = "produktionswerkNummer", qualifiedByName = "mapEmptyString")
  @Mapping(target = "deltaWeight", source = "deltagewicht", qualifiedByName = "parseWeight")
  @Mapping(target = "consumingMarket", source = "einsatzland", qualifiedByName = "consumingMarket")
  @Mapping(target = "registrationCertificateNumber", source = "kfzBriedNr", qualifiedByName = "mapEmptyString")
  @Mapping(target = "registrationCertificateDispatchDate", source = "briefversandDate", qualifiedByName = "stringToLocalDate")
  @Mapping(target = "bankStatusFinal", source = "datumBankStatusFinal", qualifiedByName = "mapEmptyString")
  @Mapping(target = "hinweis", source = "hinweis", qualifiedByName = "mapHinweis")
  void enrichOrder(AfabDataReplicationDto retrievedData, @MappingTarget Order order);

  @Named("afabDateFormat")
  default String formatDate(LocalDate date) {
    if (Objects.isNull(date)) {
      return null;
    }
    return DD_MM_YYYY_DTF.format(date);
  }

  @Named("afabDateFormat")
  default String formatDate(ZonedDateTime date) {
    if (Objects.isNull(date)) {
      return null;
    }
    return DD_MM_YYYY_DTF.format(date);
  }

  @Named("toInt")
  default Integer toInt(Double weight) {
    return weight.intValue();
  }

  @Named("consumingMarket")
  default String consumingMarket(String market) {
    return StringUtils.isEmpty(market) ||
        market.equals(DE_MARKET_CODE_AFAB) ? DE_MARKET_CODE : market;
  }

  @Named("targetMarket")
  default String mapMarket(String market) {
    var value = Optional.ofNullable(market)
                        .orElse(BLANK);
    return value.equals(DE_MARKET_CODE) ? DE_MARKET_CODE_AFAB : value;
  }

  @Named("mapEmptyString")
  default String mapEmptyString(String text) {
    return StringUtils.isEmpty(text) ? null : text;
  }

  @Named("mapHinweis")
  default String mapHinweis(String hinweis) {
    return StringUtils.isEmpty(hinweis) ? null : hinweis.strip()
                                                        .replace(OmConstants.POINT, BLANK);
  }

  @Named("parsePrice")
  @SneakyThrows
  default Double parsePriceToDouble(String text) {
    if (StringUtils.isNotBlank(text)) {
      try {
        var europeanLocale = Locale.GERMAN;
        var numberFormat = NumberFormat.getNumberInstance(europeanLocale);
        return numberFormat.parse(text)
                           .doubleValue();
      } catch (ParseException ignored) {
      }
    }
    return null;
  }

  @Named("parseWeight")
  @SneakyThrows
  default Double parseWeightToDouble(String text) {
    if (StringUtils.isNotBlank(text)) {
      try {
        String numericString = text.replaceAll("[^0-9]", "");
        return Double.parseDouble(numericString);
      } catch (NumberFormatException ignored) {
      }
    }
    return ZERO;
  }

  @Named("stringToLocalDate")
  default LocalDate stringToLocalDate(String dateStr) {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.AFAB_DATE_PATTERN);
    if (StringUtils.isNotBlank(dateStr)) {
      if (dateStr.startsWith("00")) {
        dateStr = "01" + dateStr.substring(2);
      }
      return LocalDate.parse(dateStr, dtf);
    }
    return null;
  }

  @Named("optionCodeNames")
  default List<String> optionCodesMapper(List<VehicleConfigurationEquipmentDto> options) {
    return OptionPicker.filterOptionCodes(options);
  }

  @Named("customerOptionCodeNames")
  default List<String> customerOptionCodesMapper(List<VehicleConfigurationEquipmentDto> options) {
    return OptionPicker.filterCustomerOptionCodes(options);
  }

  @Named("colorCodeName")
  default String colorCodeMapper(List<VehicleConfigurationEquipmentDto> options) {
    return OptionPicker.filterColorCode(options);
  }

  @Named("rhmOrdersMapper")
  default List<ApiV1RmhOrderResponse> rhmOrdersMapper(List<Order> source) {
    return source.stream()
                 .map(OrderMapper.INSTANCE::toRmhResponse)
                 .toList();
  }

  @Named("customerModelNameMapper")
  default String mapCustomerModelName(Order source) {
    return source.getBrand().isEuraMobil()
        ? source.getCustomerModelName()
        : StringUtils.EMPTY;
  }

  default OrderStatus defaultOrderStatus() {
    return OrderStatusUtils.defaultOrderStatus();
  }
}
