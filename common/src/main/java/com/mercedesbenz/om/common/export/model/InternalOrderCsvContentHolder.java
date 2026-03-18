package com.mercedesbenz.om.common.export.model;

import static com.mercedesbenz.om.common.util.OmConstants.BLANK;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.LEGACY_CODE_TYPE_NINE;
import static com.mercedesbenz.om.common.util.OmConstants.MM_YYYY_DTF;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_COSTS_OPTION_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.RUCKRUSTUNG_LEGACY_CODE_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.ZERO;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.mercedesbenz.om.common.dto.OrderExportDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.PriceInformationDto;
import com.mercedesbenz.om.common.entity.AbhScope;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.export.util.FormatCodesUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.PriceUtils;
import com.mercedesbenz.om.common.util.SalesOrderUtils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class InternalOrderCsvContentHolder extends BaseContentHolder {

  private String orderDate;
  private String dealNumber;
  private String orderNumber;
  private String commissionNumber;
  private String baumuster;
  private String nst;
  private String portfolioId;
  private String portfolioModelName;
  private String changeabilityDate;
  private String cancellationDate;
  private String calculatedCompletion;
  private String calculatedCompletionMonth;
  private String invoiceDate;
  private String invoiceNumber;
  private String requestedDeliveryPeriod;
  private String lastModified;
  private String status;
  private String statusDescription;
  private String codes;
  private String codesDescription;
  private String initCodes;
  private String initCodesDescription;
  private String addedCodes;
  private String addedCodesDescription;
  private String removedCodes;
  private String removedCodesDescription;
  private String colorCode;
  private String colorDescription;
  private String deltaWeightKg;
  private String targetCountryCode;
  private String targetCountryDescription;
  private String pricingCountry;
  private String pricingCountryDescription;
  private String baseVehicleDiscountPercentage;
  private String specialEquipmentDiscountPercentage;
  private String baseVehiclePriceInEUR;
  private String baseVehiclePriceDiscount;
  private String totalOptionListPriceInEUR;
  private String listPricePerColorInEUR;
  private String bodybuilderWorkCost;
  private String inclRetrofitting;
  private String returnCostLfa; 
  private String includedTransportationCostInEUR;
  private String totalOptionPriceDiscount;
  private String totalVehicleListPriceInEUR;
  private String orderRequestNetPriceInEUR;
  private String totalExtrasPrice;
  private String totalVehiclePriceDiscInclExtras;
  private String factoryConfirmedNetPriceInEUR;
  private String includedTransportationCostInEUR2;
  private String tosKey;
  private String deliveryLocation;
  private String vin;
  private String plannedDeliveryDate;
  private String plannedDeliveryDateInclLeadtime;
  private String deliveryDateQuota;
  private String plantId;
  private String plantDescription;
  private String productionNumber;
  private String productionStart;
  private String productionCompleted;
  private String vehicleDispatched;
  private String pdi;
  private String bankStatusFinal;
  private String registrationCertificateNo;
  private String registrationCertificateDispatchDate;
  private Boolean leasing;
  private String errorMessage;
  private String customerComment;
  private String internalComment;
  private String belegnummer;
  private String dltPlanCustomerHandover;
  private String ibisNumber;
  private String abhPartner;
  private String building;
  private String street;
  private String zipcode;
  private String location;  
  private static boolean isOrgUk;

  public static InternalOrderCsvContentHolder fromOrder(
		  OrderExportDto source,List<AbhScope> abhScope,
	      String fileType, boolean isUk, boolean isBwfpsOrder) {	  
	isOrgUk = isUk;
//			source.getBrand().isOrganizationLevelUk();
//    var isBwfpsOrder = BWFPS.equalsIgnoreCase(source.getBrand()
//                                                    .getName());
    var colorOption = source.getColorOption();
    var currency = colorOption
        .map(VehicleConfigurationEquipmentDto::getPriceInformation)
        .map(PriceInformationDto::getCurrency)
        .orElse(EMPTY);
    var baseVehiclePrice =
        Optional.ofNullable(source.getBaseVehiclePrice())
                .map(BigDecimal::doubleValue)
                .map(PriceUtils::roundToHundredths)
                .orElse(ZERO);
    var totalOptionListPrice =
        Optional.ofNullable(source.getAdditionalOptionsPrice())
                .map(PriceUtils::roundToHundredths)
                .orElse(ZERO);
    var baseVechiclePriceDiscount = Optional.ofNullable(SalesOrderUtils.calculateBaseVehiclePriceDiscount(
									    		source.getVehicleConfiguration().getVehicleConfigurationEquipments(),
									    		source.getBaseVehiclePrice().doubleValue(),
									    		Optional.ofNullable(source.getDiscountBaseVehicle()).orElse(ZERO)))
								    			.map(PriceUtils::roundToHundredths)
								    			.orElse(ZERO);
    var totalOptionPriceDiscount = Optional.ofNullable(SalesOrderUtils.calculateTotalOptionPriceDiscount(source.getVehicleConfiguration().getVehicleConfigurationEquipments(),
    		Optional.ofNullable(source.getDiscountEquipment()).orElse(ZERO) ))
								    		.map(PriceUtils::roundToHundredths)
											.orElse(ZERO);
    var totalExtrasPrice = Optional.ofNullable(SalesOrderUtils.calculateTotalExtraCosts(source.getVehicleConfiguration().getVehicleConfigurationEquipments()))
						    		.map(PriceUtils::roundToHundredths)
									.orElse(ZERO);
    var totalVehiclePriceDiscInclExtras = Optional.ofNullable(SalesOrderUtils.calculateTotalVehiclePriceDiscInclExtras(source.getNetVehiclePrice(), totalExtrasPrice))
										    		.map(PriceUtils::roundToHundredths)
													.orElse(ZERO);
    
    var inclRetrofitting = Optional.ofNullable(SalesOrderUtils.calculateInclRetrofitting(source.getVehicleConfiguration().getVehicleConfigurationEquipments()))
						    		.map(PriceUtils::roundToHundredths)
									.orElse(ZERO);

    var uberfuhrungskosten = source.getOptions()
                                   .stream()
                                   .filter(code -> nonNull(code.getLegacyCodeType()))
                                   .filter(
                                       code -> Optional.ofNullable(code.getLegacyCodeType())
                                                       .map(legacyCodeType -> legacyCodeType.equals(
                                                           LEGACY_CODE_TYPE_NINE))
                                                       .orElse(false)
                                   )
                                   .map(code -> code.getPriceInformation()
                                                    .getNetPrice())
                                   .mapToDouble(Double::doubleValue)
                                   .sum();
    var parsedRequestData = extractValueFromXml(source.getRequest(), isBwfpsOrder);
//  var belegnummer = extractValueFromXml(source.getRequest(), OmConstants.BELEGNUMMER);
//  var building = extractValueFromXml(source.getRequest(), OmConstants.BUILDING);
//  var street = extractValueFromXml(source.getRequest(), OmConstants.STREET);
//  var zipcode = extractValueFromXml(source.getRequest(), OmConstants.ZIPCODE);
//  var location = extractValueFromXml(source.getRequest(), OmConstants.LOCATION);

    LocalDate pdi1 = source.getPdi();
    return InternalOrderCsvContentHolder.builder()
                                        .orderDate(
                                            Optional.ofNullable(source.getCreatedDate())
                                                    .map(DD_MM_YYYY_DTF::format)
                                                    .orElse(BLANK))
                                        .dealNumber(
                                            Optional.ofNullable(source.getDealNumber())
                                                    .orElse(BLANK))
                                        .orderNumber(
                                            Optional.ofNullable(source.getExternalOrderId())
                                                    .orElse(BLANK))
                                        .commissionNumber(Optional.ofNullable(source.getNumber())
                                                                  .orElse(BLANK))
                                        .baumuster(Optional.ofNullable(source.getBaumuster())
                                                           .orElse(BLANK))
                                        .nst(Optional.ofNullable(source.getNst())
                                                     .orElse(BLANK))
                                        .portfolioId(nonNull(source.getPortfolioId()) ? String.valueOf(source.getPortfolioId())
                                        		:BLANK)
                                        .portfolioModelName(
                                            Optional.ofNullable(source.getCustomerModelName())
                                                    .orElse(BLANK))
                                        .calculatedCompletion(
                                            formatAndConvertDateIfExists(
                                                source.getCalculatedProductionDateTo(),
                                                DD_MM_YYYY_DTF))
                                        .requestedDeliveryPeriod(
                                            SalesOrderUtils.datesToPeriod(
                                                source.getRequestedDeliveryDateFrom(),
                                                source.getRequestedDeliveryDateTo()))
                                        .invoiceDate(
                                            formatAndConvertDateIfExists(source.getInvoiceDate(),
                                                DD_MM_YYYY_DTF))
                                        .invoiceNumber(ofNullable(source.getInvoiceNo())
                                                .orElse(BLANK))
                                        .changeabilityDate(
                                            formatAndConvertDateIfExists(
                                                source.getChangeabilityDate(),
                                                DD_MM_YYYY_DTF))
                                        .cancellationDate(
                                            formatAndConvertDateIfExists(
                                                source.getCancellationDate(),
                                                DD_MM_YYYY_DTF))
                                        .lastModified(
                                            Optional.ofNullable(source.getLastModifiedDate())
                                                    .map(DD_MM_YYYY_DTF::format)
                                                    .orElse(BLANK))
                                        .status(source
                                                      .getColor()
                                                      .name())
                                        .statusDescription(source
                                                                 .getDescription())
                                        .codes(FormatCodesUtil.formatCodes(source.getOptions() , fileType) )
                                        .codesDescription(FormatCodesUtil.formatCodesDescription(source.getOptions()))
                                        .initCodes(FormatCodesUtil.formatCodes(source.getInitialOptions() , fileType))
                                        .initCodesDescription(FormatCodesUtil.formatCodesDescription(source.getInitialOptions()))
                                        .addedCodes(FormatCodesUtil.formatCodes(source.getAddedOptions(), fileType) )
			                              .addedCodesDescription(FormatCodesUtil.formatCodesDescription(source.getAddedOptions()))
			                              .removedCodes(FormatCodesUtil.formatCodes(source.getRemovedOptions(), fileType) )
			                              .removedCodesDescription(FormatCodesUtil.formatCodesDescription(source.getRemovedOptions()))
	                                    .colorCode(
                                            colorOption.map(
                                                           VehicleConfigurationEquipmentDto::getCode)
                                                       .orElse(BLANK))
                                        .colorDescription(
                                            colorOption.map(
                                                           VehicleConfigurationEquipmentDto::getName)
                                                       .orElse(BLANK))
                                        .deltaWeightKg(String.valueOf(Optional.ofNullable(source.getDeltaWeight())
                                                               .orElse(ZERO)))
                                        .targetCountryCode(
                                            Optional.ofNullable(source.getConsumingMarket())
                                                    .orElse(BLANK))
                                        .targetCountryDescription(Optional.ofNullable(source.getTargetCountry())
                                                                          .orElse(BLANK))
                                        .pricingCountry(
                                            Optional.ofNullable(source.getOrderingMarket())
                                                    .orElse(BLANK))
                                        .pricingCountryDescription(
                                            Optional.ofNullable(source.getPricingCountry())
                                                    .orElse(BLANK))
                                        .baseVehicleDiscountPercentage(String.valueOf(
                                                Optional.ofNullable(source.getDiscountBaseVehicle())
                                                        .orElse(ZERO)))
                                            .specialEquipmentDiscountPercentage(String.valueOf(
                                                Optional.ofNullable(source.getDiscountEquipment())
                                                        .orElse(ZERO)))
                                        .baseVehiclePriceInEUR(String.valueOf(baseVehiclePrice))
                                        .baseVehiclePriceDiscount(String.valueOf(baseVechiclePriceDiscount))
                                        .totalOptionListPriceInEUR(String.valueOf(totalOptionListPrice))
                                        .listPricePerColorInEUR(String.valueOf(
                                            colorOption
                                                .map(
                                                    VehicleConfigurationEquipmentDto::getPriceInformation)
                                                .map(PriceInformationDto::getNetPrice)
                                                .map(PriceUtils::roundToHundredths)
                                                .orElse(0.0)))
                                        .bodybuilderWorkCost(String.valueOf(
                                                Optional.ofNullable(source.getBodybuilderWorkCost())
                                                        .map(PriceUtils::roundToHundredths)
                                                        .orElse(ZERO)))
                                        .inclRetrofitting(String.valueOf(inclRetrofitting))
                                        .returnCostLfa(String.valueOf(isBwfpsOrder ?
                                                Optional.ofNullable(source.getVehicleConfiguration())
                                                        .flatMap(
                                                            o -> o.getVehicleConfigurationEquipments()
                                                                  .stream()
                                                                  .filter(code -> nonNull(
                                                                      code.getLegacyCodeType()))
                                                                  .filter(
                                                                      code -> nonNull(code.getCode()))
                                                                  .filter(e ->
                                                                      RUCKRUSTUNG_LEGACY_CODE_TYPE.equals(
                                                                          e.getLegacyCodeType())
                                                                      && RETURN_COSTS_OPTION_CODE.equals(
                                                                          e.getCode()))
                                                                  .findFirst()
                                                                  .map(
                                                                      returnCostOption -> PriceUtils.roundToHundredths(
                                                                          returnCostOption.getPriceInformation()
                                                                                          .getNetPrice())))
                                                        .orElse(ZERO) : ZERO))
                                        .includedTransportationCostInEUR(String.valueOf(Optional.ofNullable(uberfuhrungskosten)
                                        		.map(PriceUtils::roundToHundredths)
                                                .orElse(ZERO)))                                        		
                                        .totalOptionPriceDiscount(String.valueOf(totalOptionPriceDiscount))
                                        .totalVehicleListPriceInEUR(String.valueOf(
                                        		Optional.ofNullable(source.getTotalVehiclePrice())
                                                .map(PriceUtils::roundToHundredths)
                                                .orElse(ZERO)))
                                        .orderRequestNetPriceInEUR(String.valueOf(
                                        		Optional.ofNullable(source.getNetVehiclePrice())
                                        		.map(BigDecimal::doubleValue)
                                                    .map(PriceUtils::roundToHundredths)
                                                    .orElse(ZERO)))
                                        .totalExtrasPrice(String.valueOf(totalExtrasPrice))
                                        .totalVehiclePriceDiscInclExtras(String.valueOf(totalVehiclePriceDiscInclExtras))                                        
                                        .factoryConfirmedNetPriceInEUR(String.valueOf(
                                                Optional.ofNullable(source.getNetOrderValue())
                                                        .map(PriceUtils::roundToHundredths)
                                                        .orElse(ZERO)))
                                        .includedTransportationCostInEUR2(String.valueOf(
                                                Optional.ofNullable(source.getTransportationCost())
                                                .orElse(ZERO)))
                                        .tosKey(Optional.ofNullable(source.getTosKey())
                                                        .orElse(BLANK))
                                        .deliveryLocation(
                                            Optional.ofNullable(source.getName())                                                    
                                                    .orElse(BLANK))
                                        .vin(Optional.ofNullable(source.getVin())
                                                     .orElse(BLANK))
                                        .calculatedCompletionMonth(
                                            Optional.ofNullable(
                                                        source.getCalculatedProductionDateTo())
                                                    .map(MM_YYYY_DTF::format)
                                                    .orElse(BLANK))
                                        .plannedDeliveryDate(
                                            formatAndConvertDateIfExists(
                                                source.getPlannedDeliveryDate(),
                                                DD_MM_YYYY_DTF))
                                        .plannedDeliveryDateInclLeadtime(
                                        		formatAndConvertDateIfExists(
                                                        source.getPlannedDeliveryDateInclLeadtime(),
                                                        DD_MM_YYYY_DTF))
                                        .deliveryDateQuota(
                                            formatAndConvertDateIfExists(
                                                source.getDeliveryDateQuota(),
                                                DD_MM_YYYY_DTF))
                                        .plantId(Optional.ofNullable(source.getPlantId())
                                                         .orElse(BLANK))
                                        .plantDescription(Optional.ofNullable(source.getPlantName())
                                                                  .orElse(BLANK))
                                        .productionNumber(Optional.ofNullable(source.getProductionNumber())
                                                .orElse(BLANK))
                                        .productionStart(
                                            formatAndConvertDateIfExists(
                                                source.getVehicleProductionStartDate(),
                                                DD_MM_YYYY_DTF))
                                        .productionCompleted(
                                            formatAndConvertDateIfExists(
                                                source.getVehicleProductionEndDate(),
                                                DD_MM_YYYY_DTF))
                                        .vehicleDispatched(
                                            formatAndConvertDateIfExists(
                                                source.getVehicleDispatchDate(),
                                                DD_MM_YYYY_DTF))
                                        .pdi(formatAndConvertDateIfExists(pdi1, DD_MM_YYYY_DTF))
                                        .bankStatusFinal(
                                            Optional.ofNullable(source.getBankStatusFinal())
                                                    .orElse(BLANK))
                                        .registrationCertificateNo(
                                            Optional.ofNullable(
                                                        source.getRegistrationCertificateNumber())
                                                    .orElse(BLANK))
                                        .registrationCertificateDispatchDate(
                                            formatAndConvertDateIfExists(
                                                source.getRegistrationCertificateDispatchDate(),
                                                DD_MM_YYYY_DTF))
                                        .leasing(Optional.ofNullable(source.getIsLeasing())
                                                         .orElse(Boolean.FALSE))
                                        .errorMessage(Optional.ofNullable(source.getErrorReason())
                                                              .orElse(BLANK))
                                        .customerComment(Optional.ofNullable(source.getComment())
                                                                 .orElse(BLANK))
                                        .internalComment(
                                            Optional.ofNullable(source.getInternalComment())
                                                    .orElse(BLANK))
                                        .belegnummer(parsedRequestData.getBelegnummer())
                                        .dltPlanCustomerHandover(
                                            formatAndConvertDateIfExists(
                                                source.getPlannedDeliveryDate(),
                                                DD_MM_YYYY_DTF))
                                        .ibisNumber(Optional.ofNullable(source.getIbisNumber())
                                                            .orElse(BLANK))
                                        .abhPartner(abhScope.stream()
                                                            .filter(option -> option.getOrderId()
                                                                                    .equals(
                                                                                        source.getId()))
                                                            .map(AbhScope::getAbhName)
                                                            .sorted()
                                                            .collect(
                                                                Collectors.joining(
                                                                    OmConstants.COMMA)))
                                        .building(parsedRequestData.getBuilding())
                                        .street(parsedRequestData.getStreet())
                                        .zipcode(parsedRequestData.getZipcode())
                                        .location(parsedRequestData.getLocation())
                                        .build();
  }
  
  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  protected static class ParsedRequestData {
	  private String belegnummer;
	  private String building;
	  private String street;
	  private String zipcode;
	  private String location;
  }
  
  public static ParsedRequestData extractValueFromXml(String request, boolean isBwfpsOrder) {
	  log.debug("Entering IntOrderCsvContentHolder :: extractValueFromXml()");
      if (!isBwfpsOrder) {
          return new ParsedRequestData(BLANK, BLANK, BLANK, BLANK,BLANK);
      }
      ParsedRequestData parsedData = new ParsedRequestData();
      try {
          // Parse XML once
          DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
          factory.setExpandEntityReferences(false);
          DocumentBuilder builder = factory.newDocumentBuilder();
          Document document = builder.parse(new InputSource(new StringReader(request)));
          // Initialize XPath
          XPathFactory xPathFactory = XPathFactory.newInstance();
          XPath xpath = xPathFactory.newXPath();
          // Define XPath expressions for required fields
          String belegnummerPath = "//E1EDK01/BELNR";
          String locationPath = "//E1EDKA1/ORT01";
          String buildingPath = "//E1EDKA1/NAME1";
          String streetPath = "//E1EDKA1/STRAS";
          String zipcodePath = "//E1EDKA1/PSTLZ";
          
          parsedData.setBelegnummer(getXPathValue(xpath, document, belegnummerPath, OmConstants.BELEGNUMMER));
          parsedData.setBuilding(getXPathValue(xpath, document, buildingPath, OmConstants.BUILDING));
          parsedData.setStreet(getXPathValue(xpath, document, streetPath, OmConstants.STREET));
          parsedData.setLocation(getXPathValue(xpath, document, locationPath, OmConstants.LOCATION));
          parsedData.setZipcode(getXPathValue(xpath, document, zipcodePath, OmConstants.ZIPCODE));
      } catch (Exception e) {
    	  log.error("Error extracting data from XML for order" + e.getMessage());
          return new ParsedRequestData(BLANK, BLANK, BLANK, BLANK,BLANK);
      }
      return parsedData;
  }
  
  private static String getXPathValue(XPath xpath, Document doc, String expression, String root) {
      try {
          XPathExpression xPathExpression = xpath.compile(expression);
          return (String) xPathExpression.evaluate(doc, XPathConstants.STRING);
      } catch (Exception e) {
    	  log.error(root+" element not found");
	      return OmConstants.BLANK;
      }
  }
  

  private static String extractValueFromXml(String xmlData, String root) {
    try {
      log.info("Entering IntOrderCsvContentHolder :: extractValueFromXml() for " + root);
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document document = builder.parse(new InputSource(new StringReader(xmlData)));
      XPathFactory xpathFactory = XPathFactory.newInstance();
      XPath xpath = xpathFactory.newXPath();
      XPathExpression ep = null;
      if (root.equals(OmConstants.BELEGNUMMER)) {
        ep = xpath.compile("//E1EDK01/BELNR");
      }
      if (root.equals(OmConstants.BUILDING)) {
        ep = xpath.compile("//E1EDKA1/NAME1");
      }
      if (root.equals(OmConstants.STREET)) {
        ep = xpath.compile("//E1EDKA1/STRAS");
      }
      if (root.equals(OmConstants.ZIPCODE)) {
        ep = xpath.compile("//E1EDKA1/PSTLZ");
      }
      if (root.equals(OmConstants.LOCATION)) {
        ep = xpath.compile("//E1EDKA1/ORT01");
      }
      NodeList nodeList = null;
      if(Objects.nonNull(ep))
          nodeList = (NodeList) ep.evaluate(document, XPathConstants.NODESET);
      if (Objects.nonNull(nodeList) && nodeList.getLength() > 0) {
        return nodeList.item(0)
                       .getTextContent();
      } else {
        log.error(root + " element not found");
        return OmConstants.BLANK;
      }
    } catch (Exception e) {
      log.error("Error extracting data from XML for " + root + " " + e.getMessage());
      return OmConstants.BLANK;
    }
  }

  private static String formatAndConvertDateIfExists(LocalDate input, DateTimeFormatter formatter) {
    return Optional.ofNullable(input)
                   .map(formatter::format)
                   .orElse(BLANK);
  }

  @Override
  public Object[] getContent() {	  
	if (isOrgUk) {
    return new Object[]{
        orderDate,
        dealNumber,
        orderNumber,
        commissionNumber,
        baumuster,
        nst,
        portfolioId,
        portfolioModelName,
        changeabilityDate,
        cancellationDate,
        calculatedCompletion,
        calculatedCompletionMonth,
        invoiceDate,
        invoiceNumber,
        requestedDeliveryPeriod,
        lastModified,
        status,
        statusDescription,
        codes,
        codesDescription,
        initCodes, 
        initCodesDescription,
        addedCodes,
        addedCodesDescription,
        removedCodes,
        removedCodesDescription,
        colorCode,
        colorDescription,
        deltaWeightKg,
        targetCountryCode,
        targetCountryDescription,
        pricingCountry,
        pricingCountryDescription,        
		baseVehicleDiscountPercentage,
		specialEquipmentDiscountPercentage,
		baseVehiclePriceInEUR,
		baseVehiclePriceDiscount,
		totalOptionListPriceInEUR,
		listPricePerColorInEUR,
		bodybuilderWorkCost,
		inclRetrofitting,
		returnCostLfa,
		includedTransportationCostInEUR,
		totalOptionPriceDiscount,
		totalVehicleListPriceInEUR,
		orderRequestNetPriceInEUR,
		totalExtrasPrice,
		totalVehiclePriceDiscInclExtras,
		factoryConfirmedNetPriceInEUR,
		includedTransportationCostInEUR2,
        tosKey,
        deliveryLocation,
        vin,
        plannedDeliveryDate,
        plannedDeliveryDateInclLeadtime,
        deliveryDateQuota,
        plantId,
        plantDescription,
        productionNumber,
        productionStart,
        productionCompleted,
        vehicleDispatched,
        pdi,
        bankStatusFinal,
        registrationCertificateNo,
        registrationCertificateDispatchDate,
        leasing,
        errorMessage,
        customerComment,
        internalComment,
        belegnummer,
        dltPlanCustomerHandover,
        ibisNumber,
        abhPartner,
        building,
        street,
        zipcode,
        location
    };}
	else {
		 return new Object[]{
		 orderDate,
	        orderNumber,
	        commissionNumber,
	        baumuster,
	        nst,
	        portfolioId,
	        portfolioModelName,
	        changeabilityDate,
	        cancellationDate,
	        calculatedCompletion,
	        calculatedCompletionMonth,
	        invoiceDate,
	        invoiceNumber,
	        requestedDeliveryPeriod,
	        lastModified,
	        status,
	        statusDescription,
	        codes,
	        codesDescription,
	        initCodes, 
	        initCodesDescription,
	        addedCodes,
	        addedCodesDescription,
	        removedCodes,
	        removedCodesDescription,
	        colorCode,
	        colorDescription,
	        deltaWeightKg,
	        targetCountryCode,
	        targetCountryDescription,
	        pricingCountry,
	        pricingCountryDescription,        
			baseVehicleDiscountPercentage,
			specialEquipmentDiscountPercentage,
			baseVehiclePriceInEUR,
			baseVehiclePriceDiscount,
			totalOptionListPriceInEUR,
			listPricePerColorInEUR,
			bodybuilderWorkCost,
			inclRetrofitting,
			returnCostLfa,
			includedTransportationCostInEUR,
			totalOptionPriceDiscount,
			totalVehicleListPriceInEUR,
			orderRequestNetPriceInEUR,
			factoryConfirmedNetPriceInEUR,
			includedTransportationCostInEUR2,
	        tosKey,
	        deliveryLocation,
	        vin,
	        plannedDeliveryDate,
	        plannedDeliveryDateInclLeadtime,
	        deliveryDateQuota,
	        plantId,
	        plantDescription,
	        productionNumber,
	        productionStart,
	        productionCompleted,
	        vehicleDispatched,
	        pdi,
	        bankStatusFinal,
	        registrationCertificateNo,
	        registrationCertificateDispatchDate,
	        leasing,
	        errorMessage,
	        customerComment,
	        internalComment,
	        belegnummer,
	        dltPlanCustomerHandover,
	        ibisNumber,
	        abhPartner,
	        building,
	        street,
	        zipcode,
	        location
	};}
  }
}
