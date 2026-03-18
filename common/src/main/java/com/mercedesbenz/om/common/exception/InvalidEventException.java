package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidEventException extends RuntimeException {

    public static final String DEFAULT_MSG = "Event couldn't be null or empty";

    public InvalidEventException() {
        super(DEFAULT_MSG);
    }
}
