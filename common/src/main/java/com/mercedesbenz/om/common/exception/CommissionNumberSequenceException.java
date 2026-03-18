package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CommissionNumberSequenceException extends RuntimeException {

    public CommissionNumberSequenceException(String message) {
        super(message);
    }
}

