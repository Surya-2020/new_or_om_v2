package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.ADDITIONAL_FIELDS;
import static com.mercedesbenz.om.common.util.OmConstants.CUSTOMERINFO_FIELDS;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_FIELDS;
import static com.mercedesbenz.om.common.util.OmConstants.CESAR_RETRIGGER_ERROR_CODES;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.isBlank;

import java.util.List;


import com.mercedesbenz.om.common.entity.CustomerInfo;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;

public class ValidationUtils {

	public static List<String> validateFields(List<String> emptyFields, MasterData masterData) {
		
		if (nonNull(masterData)) {
			if (isBlank(masterData.getBaumuster())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(0));
			}
			if (isBlank(masterData.getNst())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(1));
			}
			if (isBlank(masterData.getSalesReferenceName())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(2));
			}
			if (isNull(masterData.getConfiguration()) || isNull(masterData.getConfiguration().getBasePrice())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(3));
			}
			if (isNull(masterData.getPricingDate())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(4));
			}
			if(isNull(masterData.getCountry()) || isBlank(masterData.getCountry().getIsoCountryCode())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(5));
			}
			if(isNull(masterData.getBrand().getTargetMarket())) {
				emptyFields.add(ADDITIONAL_FIELDS.get(6));
			}
			
		}
		return emptyFields;
	}

	public static List<String> validateCustomerInfo(List<String> emptyFields, CustomerInfo customerInfo) {
		if (isNull(customerInfo)) {
			return CUSTOMERINFO_FIELDS;
		} else {
			if (isBlank(customerInfo.getBillingAccount())) {
				emptyFields.add(CUSTOMERINFO_FIELDS.get(0));
			}
			if (isBlank(customerInfo.getDealer())) {
				emptyFields.add(CUSTOMERINFO_FIELDS.get(1));
			}
			if (isBlank(customerInfo.getVehicleUsage())) {
				emptyFields.add(CUSTOMERINFO_FIELDS.get(2));
			}
			if (isBlank(customerInfo.getStockFlc())) {
				emptyFields.add(CUSTOMERINFO_FIELDS.get(3));
			}
		}
		return emptyFields;
	}
	
	public static List<String> validateOrderFields(List<String> emptyFields, Order order) {
		if (nonNull(order)) {
			if (isBlank(order.getNumber())) {
				emptyFields.add(ORDER_FIELDS.get(0));
			}
			if (isBlank(order.getExternalReferenceNumber())) {
				emptyFields.add(ORDER_FIELDS.get(1));
			}
			if(isNull(order.getRequestedDeliveryDateFrom())) {
				emptyFields.add(ORDER_FIELDS.get(2));
			}
			if(isNull(order.getRequestedDeliveryDateTo())) {
				emptyFields.add(ORDER_FIELDS.get(3));
			}
		}
		return emptyFields;
	}
	
	public static boolean checkCommissionNumNotStockVehicle(Order order) {
		var errorResaon=order.getErrorReason();
		return nonNull(order.getStatus()) && StatusState.VALIDATION_FAILED.equals(order.getStatus().getState())
				&& nonNull(errorResaon) && CESAR_RETRIGGER_ERROR_CODES.stream().anyMatch(errorResaon ::contains);

	}
	
	

}
