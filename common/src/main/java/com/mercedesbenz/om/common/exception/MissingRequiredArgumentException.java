package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
public class MissingRequiredArgumentException extends IllegalArgumentException {

    public static final String DEFAULT_MSG = "Missing required argument";

    public MissingRequiredArgumentException(String msg) {
        super(msg);
    }

    public MissingRequiredArgumentException() {
        super(DEFAULT_MSG);
    }
}
