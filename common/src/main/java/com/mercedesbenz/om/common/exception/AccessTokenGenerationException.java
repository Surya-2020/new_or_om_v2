package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class AccessTokenGenerationException extends RuntimeException {

	public AccessTokenGenerationException(String message) {
		super(message);
	}

}
