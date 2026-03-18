package com.mercedesbenz.om.common.exception;

public class PayloadCreationException extends RuntimeException{
	
	public static final String DEFAULT_MSG = "Missing mandatory field(s) while preparing Order Request payload to Cesar.";

	public PayloadCreationException() {
		super(DEFAULT_MSG);
	}

}
