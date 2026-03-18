package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BulkOrderFileException extends RuntimeException {

    public BulkOrderFileException(String message) {
        super(String.format(message));
    }
}
