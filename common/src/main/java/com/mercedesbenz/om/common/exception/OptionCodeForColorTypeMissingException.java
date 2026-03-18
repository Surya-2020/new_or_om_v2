package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class OptionCodeForColorTypeMissingException extends IllegalArgumentException {

    public static final String DEFAULT_MSG = "Bad request. Option code for the colour type \"C\" is empty";

    public OptionCodeForColorTypeMissingException() {
        super(DEFAULT_MSG);
    }
}
