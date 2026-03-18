package com.mercedesbenz.om.common.exception;

public class CesarOrderRequestException extends RuntimeException{
	
	public static final String DEFAULT_MSG = "Exception occured while placing order request to Cesar.";

	public CesarOrderRequestException() {
		super(DEFAULT_MSG);
	}


}
