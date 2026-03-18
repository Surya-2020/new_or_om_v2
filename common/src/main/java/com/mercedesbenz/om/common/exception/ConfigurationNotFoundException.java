package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ConfigurationNotFoundException extends RuntimeException {

    public static final String DEFAULT_MSG = "CCS response fetching was not successful";
    public static final String CUSTOM_MSG_WITH_PARAMS = "Configuration for the date %S not found. " +
            "Error message: %s";
    public static final String CUSTOM_MSG_WITH_PARAM = "Configuration not found. " +
            "Error message from CCS: %s";

    public ConfigurationNotFoundException() {
        super(DEFAULT_MSG);
    }

    public ConfigurationNotFoundException(String date, String message) {
        super(String.format(CUSTOM_MSG_WITH_PARAMS, date, message));
    }

    public ConfigurationNotFoundException(String message) {
        super(String.format(CUSTOM_MSG_WITH_PARAM, message));
    }

}
