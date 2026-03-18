package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import java.util.List;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(uses = {ZonedDateTimeMapper.class}, builder = @Builder(disableBuilder = true))
public interface VanDCDataMapper extends Mappable<VanDCData, VanDCDataDto> {

  VanDCDataMapper INSTANCE = Mappers.getMapper(VanDCDataMapper.class);

  @Mapping(target = "baumuster", source = "orderConfigurations.baumuster")
  @Mapping(target = "orderConfigEquipments", source = "orderConfigurations.orderConfigEquipments")
  @Mapping(target = "confirmedProductionDate", source = "confirmedProductionDate")
  @Mapping(target = "goodWillFlag", source = "afab.goodwillFlag")
  @Mapping(target = "totalQuantity", source = "afab.totalQuantity")
  @Mapping(target = "forecastModelTypeQuantity", source = "afab.forecastModelTypeQuantity")
  @Mapping(target = "plantID", source = "afab.plantID")
  @Mapping(target = "orderStatus", source = "afab.orderStatus")
  @Mapping(target = "orderdto.customerCountryCode", source = "afab.order.customerCountryCode")
  @Mapping(target = "orderdto.customerName1", source = "afab.order.customerName1")
  @Mapping(target = "orderdto.customerLocation", source = "afab.order.customerLocation")
  @Mapping(target = "orderdto.customerPostalCode", source = "afab.order.customerPostalCode")
  @Mapping(target = "orderdto.customerStreet", source = "afab.order.customerStreet")
  @Mapping(target = "invoice.customerSalutation", source = "afab.invoice.customerSalutation")
  @Mapping(target = "invoice.customerCountryCode", source = "afab.invoice.customerCountryCode")
  @Mapping(target = "invoice.customerLocation", source = "afab.invoice.customerLocation")
  @Mapping(target = "invoice.customerPostalCode", source = "afab.invoice.customerPostalCode")
  @Mapping(target = "invoice.customerStreet", source = "afab.invoice.customerStreet")
  @Mapping(target = "invoice.invoiceNo", expression = "java(getInvoiceNo(afab))")
  @Mapping(target = "invoice.invoiceStatus", source = "afab.invoice.invoiceStatus")
  @Mapping(target = "modificationPeriod", source = "afab.modificationPeriod")
  @Mapping(target = "modelkeysVehicleType", source = "afab.modelKeys.vehicleType")
  @Mapping(target = "debtorsBankAccount", source = "afab.debtorsBankAccount")
  @Mapping(target = "deliveryDateFlag", source = "afab.deliveryDateFlag")
  @Mapping(target = "volumeDiscountNumber", source = "afab.volumeDiscountNumber")
  @Mapping(target = "salesArea", source = "afab.salesArea")
  @Mapping(target = "deliveryMethod", source = "afab.deliveryMethod")
  @Mapping(target = "preOwnerType", source = "afab.preOwnerType")
  @Mapping(target = "currencyId", source = "afab.currencyId")
  @Mapping(target = "actionCosts1", source = "afab.actionCosts1")
  @Mapping(target = "actionItem1", source = "afab.actionItem1")
  @Mapping(target = "fundingType", source = "afab.fundingType")
  @Mapping(target = "customerType", source = "afab.customerType")
  @Mapping(target = "lkzDeliveryId", source = "afab.lkz.deliveryId")
  @Mapping(target = "transportationId", source = "afab.transportationId")
  @Mapping(target = "tosKey", source = "afab.tosKey")
  @Mapping(target = "orderConfirmationLock", source = "afab.orderConfirmationLock")
  @Mapping(target = "sellerAssignmentContractCompany", source = "afab.sellerAssignmentContractCompany")
  @Mapping(target = "businessdataVehicleType", source = "afab.businessData.vehicleType")
  @Mapping(target = "productionDemandDate", source = "afab.productionDemandDate")
  @Mapping(target = "deliveryPeriod", expression ="java(getDeliveryPeriod(source))" )
  @Mapping(target = "overallDeliveryDate", source = "afab.overallDeliveryDate")
  @Mapping(target = "paymentTerms", source = "afab.paymentTerms")
  @Mapping(target = "vehicleGroup", source = "afab.vehicleGroup")
  @Mapping(target = "listPriceGross", source = "afab.listPriceGross")
  @Mapping(target = "vat", source = "afab.vat")
  @Mapping(target = "totalDeliveredInProvisioningWorkingDay", source = "afab.totalDeliveredInProvisioningWorkingDay")
  @Mapping(target = "totalDeliveryDateCalculated", source = "afab.totalDeliveryDateCalculated")
  @Mapping(target = "shippingTime", source = "afab.shippingTime")
  @Mapping(target = "orderIntakeDateProductive", source = "afab.orderIntakeDateProductive")
  @Mapping(target = "flagForPRIO", source = "afab.flagForPRIO")
  @Mapping(target = "totalBodymountingWeightType", source = "afab.totalBodymountingWeightType")
  @Mapping(target = "notAmendable", source = "afab.notAmendable")
  @Mapping(target = "commissionNumber", source = "afab.commissionNumber")
  @Mapping(target = "actionArray", source = "afab.actionArray")
  @Mapping(target = "objectIdent", source = "afab.objectIdent")
  @Mapping(target = "nationalSalesType", source = "afab.nationalSalesType")
  @Mapping(target = "transpsecData193", source = "afab.transpSecData193")
  @Mapping(target = "nationalSalesTypeFlag", source = "afab.nationalSalesTypeFlag")
  @Mapping(target = "orderingMarket", source = "afab.orderingMarket")
  @Mapping(target = "orderValueExTax", source = "afab.orderValueExTax")
  @Mapping(target = "requestedDeliveryDateFrom", source = "afab.requestedDeliveryDateFrom")
  @Mapping(target = "requestedDeliveryDateTo", source = "afab.requestedDeliveryDateTo")
  @Mapping(target = "offerClassification", source = "afab.offerClassification")
  @Mapping(target = "assignmentCountry", source = "afab.assignmentCountry")
  @Mapping(target = "changeDispositiveProdDate", source = "afab.changeDispositiveProdDate")
  @Mapping(target = "latestCreationInvoiceDate", source = "afab.actualInvoiceDate")
  @Mapping(target = "assemblyStatusDate", source = "afab.assemblyStatusDate")
  @Mapping(target = "productionCompleteDate", expression="java(getProductionCompleteDate(source))")
  @Mapping(target = "factoryDeliveryStartDate", expression = "java(getFactoryDeliveryStartDate(source))")
  @Mapping(target = "totalBodymountingWeight", source = "afab.totalBodymountingWeight")
  @Mapping(target = "productionNumber", source = "afab.productionNumber")
  @Mapping(target = "takeoverDate", expression = "java(getTakeOverDate(source))")
  @Mapping(target = "vehicleRegDocumentNo", source = "afab.vehicleRegDocumentNo")
  @Mapping(target = "vehicleRegDocumentSentDate", source = "afab.vehicleRegDocumentSentDate")
  @Mapping(target = "dcbLeasingState", source = "afab.dcbLeasingState")
  @Mapping(target = "vin", source = "afab.vin")
  @Mapping(target = "transportCostData", source = "afab.transpCostData551")
  @Mapping(target = "paint", expression = "java(getPaintCode(source))")
  @Mapping(target = "workbox", source = "afab.workbox")
  @Mapping(target = "booking", source = "afab.booking")
  @Mapping(target = "returnCode", source = "afab.returnCode")
  @Mapping(target = "versionNumber", source = "afab.versionNumber")
  @Mapping(target = "confirmedProductionMonth", source = "afab.confirmedProductionMonth")
  @Mapping(target = "languageCode", source = "afab.languageCode")
  @Mapping(target = "customerNumber", source = "afab.customerNumber")
  @Mapping(target = "consumingMarket", source = "afab.consumingMarket")
  @Mapping(target = "dispositiveEqualsProductive", source = "afab.dispositiveEqualsProductive")
  @Mapping(target = "nextAvailableHandoverDate", source = "afab.nextAvailableHandoverDate")
  @Mapping(target = "modelYear", source = "afab.modelYear")
  @Mapping(target = "afabMessages",source="afab.afabMessages")
  VanDCData toModel(VanDCDataDto source);

  List<VanDCData> toModel(List<VanDCDataDto> sources);

  @Mapping(source = "baumuster", target = "orderConfigurations.baumuster")
  @Mapping(source = "orderConfigEquipments", target = "orderConfigurations.orderConfigEquipments")
  @Mapping(source = "confirmedProductionDate", target = "confirmedProductionDate")
  @Mapping(source = "goodWillFlag", target = "afab.goodwillFlag")
  @Mapping(source = "totalQuantity", target = "afab.totalQuantity")
  @Mapping(source = "forecastModelTypeQuantity", target = "afab.forecastModelTypeQuantity")
  @Mapping(source = "plantID", target = "afab.plantID")
  @Mapping(source = "orderStatus", target = "afab.orderStatus")
  @Mapping(source = "orderdto.customerCountryCode", target = "afab.order.customerCountryCode")
  @Mapping(source = "orderdto.customerName1", target = "afab.order.customerName1")
  @Mapping(source = "orderdto.customerLocation", target = "afab.order.customerLocation")
  @Mapping(source = "orderdto.customerPostalCode", target = "afab.order.customerPostalCode")
  @Mapping(source = "orderdto.customerStreet", target = "afab.order.customerStreet")
  @Mapping(source = "invoice.customerSalutation", target = "afab.invoice.customerSalutation")
  @Mapping(source = "invoice.customerCountryCode", target = "afab.invoice.customerCountryCode")
  @Mapping(source = "invoice.customerLocation", target = "afab.invoice.customerLocation")
  @Mapping(source = "invoice.customerPostalCode", target = "afab.invoice.customerPostalCode")
  @Mapping(source = "invoice.customerStreet", target = "afab.invoice.customerStreet")
  @Mapping(source = "invoice.invoiceNo", target = "afab.invoice.invoiceNo")
  @Mapping(source = "invoice.invoiceStatus", target = "afab.invoice.invoiceStatus")
  @Mapping(source = "modificationPeriod", target = "afab.modificationPeriod")
  @Mapping(source = "modelkeysVehicleType", target = "afab.modelKeys.vehicleType")
  @Mapping(source = "debtorsBankAccount", target = "afab.debtorsBankAccount")
  @Mapping(source = "deliveryDateFlag", target = "afab.deliveryDateFlag")
  @Mapping(source = "volumeDiscountNumber", target = "afab.volumeDiscountNumber")
  @Mapping(source = "salesArea", target = "afab.salesArea")
  @Mapping(source = "deliveryMethod", target = "afab.deliveryMethod")
  @Mapping(source = "preOwnerType", target = "afab.preOwnerType")
  @Mapping(source = "currencyId", target = "afab.currencyId")
  @Mapping(source = "actionCosts1", target = "afab.actionCosts1")
  @Mapping(source = "actionItem1", target = "afab.actionItem1")
  @Mapping(source = "fundingType", target = "afab.fundingType")
  @Mapping(source = "customerType", target = "afab.customerType")
  @Mapping(source = "lkzDeliveryId", target = "afab.lkz.deliveryId")
  @Mapping(source = "transportationId", target = "afab.transportationId")
  @Mapping(source = "tosKey", target = "afab.tosKey")
  @Mapping(source = "orderConfirmationLock", target = "afab.orderConfirmationLock")
  @Mapping(source = "sellerAssignmentContractCompany", target = "afab.sellerAssignmentContractCompany")
  @Mapping(source = "businessdataVehicleType", target = "afab.businessData.vehicleType")
  @Mapping(source = "productionDemandDate", target = "afab.productionDemandDate")
  @Mapping(source = "deliveryPeriod", target = "afab.deliveryPeriod")
  @Mapping(source = "deliveryPeriod", target = "afab.deliveryPeriodVanbdi")
  @Mapping(source = "overallDeliveryDate", target = "afab.overallDeliveryDate")
  @Mapping(source = "paymentTerms", target = "afab.paymentTerms")
  @Mapping(source = "vehicleGroup", target = "afab.vehicleGroup")
  @Mapping(source = "listPriceGross", target = "afab.listPriceGross")
  @Mapping(source = "vat", target = "afab.vat")
  @Mapping(source = "totalDeliveredInProvisioningWorkingDay", target = "afab.totalDeliveredInProvisioningWorkingDay")
  @Mapping(source = "totalDeliveryDateCalculated", target = "afab.totalDeliveryDateCalculated")
  @Mapping(source = "shippingTime", target = "afab.shippingTime")
  @Mapping(source = "orderIntakeDateProductive", target = "afab.orderIntakeDateProductive")
  @Mapping(source = "flagForPRIO", target = "afab.flagForPRIO")
  @Mapping(source = "totalBodymountingWeightType", target = "afab.totalBodymountingWeightType")
  @Mapping(source = "notAmendable", target = "afab.notAmendable")
  @Mapping(source = "commissionNumber", target = "afab.commissionNumber")
  @Mapping(source = "actionArray", target = "afab.actionArray")
  @Mapping(source = "objectIdent", target = "afab.objectIdent")
  @Mapping(source = "nationalSalesType", target = "afab.nationalSalesType")
  @Mapping(source = "transpsecData193", target = "afab.transpSecData193")
  @Mapping(source = "nationalSalesTypeFlag", target = "afab.nationalSalesTypeFlag")
  @Mapping(source = "orderingMarket", target = "afab.orderingMarket")
  @Mapping(source = "orderValueExTax", target = "afab.orderValueExTax")
  @Mapping(source = "requestedDeliveryDateFrom", target = "afab.requestedDeliveryDateFrom")
  @Mapping(source = "requestedDeliveryDateTo", target = "afab.requestedDeliveryDateTo")
  @Mapping(source = "offerClassification", target = "afab.offerClassification")
  @Mapping(source = "assignmentCountry", target = "afab.assignmentCountry")
  @Mapping(source = "changeDispositiveProdDate", target = "afab.changeDispositiveProdDate")
  @Mapping(source = "latestCreationInvoiceDate", target = "afab.actualInvoiceDate")
  @Mapping(source = "assemblyStatusDate", target = "afab.assemblyStatusDate")
  @Mapping(source = "productionCompleteDate", target = "afab.productionCompleteDate")
  @Mapping(source = "productionCompleteDate", target = "afab.productionCompleteDateVanbdi")
  @Mapping(source = "factoryDeliveryStartDate", target = "afab.factoryDeliveryStartDate")
  @Mapping(source = "factoryDeliveryStartDate", target = "afab.factoryDeliveryStartDateVanbdi")
  @Mapping(source = "totalBodymountingWeight", target = "afab.totalBodymountingWeight")
  @Mapping(source = "productionNumber", target = "afab.productionNumber")
  @Mapping(source = "takeoverDate", target = "afab.takeoverDate")
  @Mapping(source = "takeoverDate", target = "afab.takeoverDateVanbdi")
  @Mapping(source = "vehicleRegDocumentNo", target = "afab.vehicleRegDocumentNo")
  @Mapping(source = "vehicleRegDocumentSentDate", target = "afab.vehicleRegDocumentSentDate")
  @Mapping(source = "dcbLeasingState", target = "afab.dcbLeasingState")
  @Mapping(source = "vin", target = "afab.vin")
  @Mapping(source = "transportCostData", target = "afab.transpCostData551")
  @Mapping(source = "paint", target = "afab.paint")
  @Mapping(source = "workbox", target = "afab.workbox")
  @Mapping(source = "booking", target = "afab.booking")
  @Mapping(source = "returnCode", target = "afab.returnCode")
  @Mapping(source = "versionNumber", target = "afab.versionNumber")
  @Mapping(source = "confirmedProductionMonth", target = "afab.confirmedProductionMonth")
  @Mapping(source = "languageCode", target = "afab.languageCode")
  @Mapping(source = "customerNumber", target = "afab.customerNumber")
  @Mapping(source = "consumingMarket", target = "afab.consumingMarket")
  @Mapping(source = "dispositiveEqualsProductive", target = "afab.dispositiveEqualsProductive")
  @Mapping(source = "nextAvailableHandoverDate", target = "afab.nextAvailableHandoverDate")
  @Mapping(source = "modelYear", target = "afab.modelYear")
  @Mapping(source = "afabMessages",target="afab.afabMessages")
  VanDCDataDto toDto(VanDCData source);
  
	default String getDeliveryPeriod(VanDCDataDto source) {
		if (source.getAfab() != null) {
			Afab afab = source.getAfab();
			return afab.getDeliveryPeriod() != null ? afab.getDeliveryPeriod()
					: (afab.getDeliveryPeriodVanbdi() != null ? afab.getDeliveryPeriodVanbdi() : null);
		} else {
			return null;
		}
	}

	default String getProductionCompleteDate(VanDCDataDto source) {
		if (source.getAfab() != null) {
			Afab afab = source.getAfab();
			return afab.getProductionCompleteDate() != null ? afab.getProductionCompleteDate()
					: (afab.getProductionCompleteDateVanbdi() != null ? afab.getProductionCompleteDateVanbdi() : null);
		} else {
			return null;
		}
	}
	
	default String getFactoryDeliveryStartDate(VanDCDataDto source) {
		if (source.getAfab() != null) {
			Afab afab = source.getAfab();
			return afab.getFactoryDeliveryStartDate() != null ? afab.getFactoryDeliveryStartDate()
					: (afab.getFactoryDeliveryStartDateVanbdi() != null ? afab.getFactoryDeliveryStartDateVanbdi()
							: null);
		} else {
			return null;
		}
	}
	
	default String getPaintCode(VanDCDataDto source){
		if(source.getAfab()!=null) {
			Afab afab = source.getAfab();
			String vanbdiPaint=source.getPaintForVanbdi();
			return afab.getPaint() != null ? afab.getPaint()
					: (vanbdiPaint != null ? vanbdiPaint : null);
		}else {
			return null;
		}
	}

	default String getInvoiceNo(Afab afab) {
		if (afab != null) {
			return afab.getInvoiceNo() != null ? afab.getInvoiceNo()
					: (afab.getInvoice() != null ? afab.getInvoice().getInvoiceNo() : null);
		} else {
			return null;
		}
	}
	
	default String getTakeOverDate(VanDCDataDto source) {
		if(source.getAfab()!=null) {
			Afab afab = source.getAfab();
			return afab.getTakeoverDate()!=null ? afab.getTakeoverDate() :afab.getTakeoverDateVanbdi();
		}
		return null;
	}

}
