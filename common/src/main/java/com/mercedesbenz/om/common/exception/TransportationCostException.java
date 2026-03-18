package com.mercedesbenz.om.common.exception;

public class TransportationCostException extends RuntimeException {

	public static final String DEFAULT_MSG = "Range already exists. In case of changes, please edit the existing Range.";

	public TransportationCostException() {
		super(DEFAULT_MSG);
	}
}
