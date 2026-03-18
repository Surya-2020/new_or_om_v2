package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BulkOrderValidationException extends RuntimeException {

    public BulkOrderValidationException(String message) {
        super(String.format(message));
    }
}
