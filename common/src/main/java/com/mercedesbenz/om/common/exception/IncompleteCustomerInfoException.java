package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class IncompleteCustomerInfoException extends RuntimeException {

	public static final String DEFAULT_MSG = "Customer information is incomplete. Please contact your key account manager";
    public static final String MSG="Missing mandatory field(s) %s .Please update the details.";
	
	public IncompleteCustomerInfoException() {
		super(DEFAULT_MSG);
	}
	
	public IncompleteCustomerInfoException(String prefix,String fields) {
		super(String.format(prefix+MSG, fields));
	}
}
