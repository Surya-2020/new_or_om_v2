package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class OnlineCodeConfigurationNotFoundException extends RuntimeException {

    public OnlineCodeConfigurationNotFoundException(String message) {
        super(message);
    }

}
