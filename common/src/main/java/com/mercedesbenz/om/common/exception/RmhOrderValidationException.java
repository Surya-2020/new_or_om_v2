package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class RmhOrderValidationException extends RuntimeException {

    public static final String DEFAULT_MSG = "Order failed validation.";
    public static final String CUSTOM_MSG_WITH_DESCRIPTION = "Order failed validation: %s";

    public RmhOrderValidationException(String description) {
        super(String.format(CUSTOM_MSG_WITH_DESCRIPTION, description));
    }

    public RmhOrderValidationException() {
        super(String.format(DEFAULT_MSG));
    }


}
