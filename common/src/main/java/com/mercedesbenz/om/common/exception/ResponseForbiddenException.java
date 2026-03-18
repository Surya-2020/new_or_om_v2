package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.FORBIDDEN)
public class ResponseForbiddenException extends RuntimeException {

	public ResponseForbiddenException(String message) {
		super(message);
	}

}
