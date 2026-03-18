package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class ResponseServerErrorException extends RuntimeException {

	public ResponseServerErrorException(String message) {
		super(message);
	}
}
