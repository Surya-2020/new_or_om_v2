package com.mercedesbenz.om.common.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConfirmationStatus {
	 	NOT_SEND_TO_CUSTOMER("Not send to customer"),
	    REQUEST_SENT("Request sent"),
	    FAILED_AFAB("Failed (AFAB)"),
	    FAILED_DELAS("Failed (Delas)"),
	    FAILED_CUSMES("Failed (CusMes)"),
	    FAILED_CUSMES_EMAIL_ID("Failed (CusMes) – Wrong E-Mail ID"),
	    SENT_TO_CUSTOMER("Sent to Customer"),
	    FAILED_ORDER_STATUS("Failed Order");
	    	    
	    private final String status;
	    
}
