package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class CesarMandatoryFieldException extends RuntimeException {

	public static final String MSG = "Missing mandatory field(s) %s for creating cesar order request";

	public CesarMandatoryFieldException(String prefix,String field) {
		super(String.format(prefix+MSG, field));
	}
}
