package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BulkOrderNotExistsException extends RuntimeException {

    public static final String DEFAULT_MSG = "No valid bulk order session found";

    public BulkOrderNotExistsException() {
        super(String.format(DEFAULT_MSG));
    }
}
