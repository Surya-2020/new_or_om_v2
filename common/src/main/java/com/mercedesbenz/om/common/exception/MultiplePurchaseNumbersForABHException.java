package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MultiplePurchaseNumbersForABHException extends RuntimeException {
    public static final String CUSTOM_MSG_WITH_ID = "Multiple purchasing numbers for one ABH were found";

    public MultiplePurchaseNumbersForABHException(String packages) {
        super(String.format(CUSTOM_MSG_WITH_ID));
    }
}
