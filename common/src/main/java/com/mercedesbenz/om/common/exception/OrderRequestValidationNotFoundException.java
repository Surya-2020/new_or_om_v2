package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class OrderRequestValidationNotFoundException extends RuntimeException {

    public static final String DEFAULT_MSG = "Saving not possible. Please provide a Validation Rule for the respective Range.";
    public OrderRequestValidationNotFoundException() {
        super(DEFAULT_MSG);
    }
}
