package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class FetchConfigurationException extends RuntimeException {

    public static final String DEFAULT_MSG = "Failed to Fetch Configuration";

    public FetchConfigurationException() {
        super(DEFAULT_MSG);
    }
}
