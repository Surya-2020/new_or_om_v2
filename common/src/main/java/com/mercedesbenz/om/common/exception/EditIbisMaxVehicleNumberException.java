package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class EditIbisMaxVehicleNumberException extends RuntimeException {

    public static final String DEFAULT_MSG = "Maximum Vehicle cannot be decreased";

    public EditIbisMaxVehicleNumberException() {
        super(DEFAULT_MSG);
    }
}
