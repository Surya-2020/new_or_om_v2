package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class BwfpsDeliveryDateException extends RuntimeException {

    public static final String DEFAULT_MSG = "LIEFDAT must be present";

    public BwfpsDeliveryDateException() {
        super(DEFAULT_MSG);
    }

}
