package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class IbisNumberExistsException extends RuntimeException {

    public static final String DEFAULT_MSG = "%s Ibis number already exists";

    public IbisNumberExistsException(String ibisNum) {
        super(String.format(DEFAULT_MSG, ibisNum));
    }
}
