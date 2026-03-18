package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class OrderNotFoundException extends EntityNotFoundException {

    public static final String DEFAULT_MSG = "Order not found";
    public static final String CUSTOM_MSG_WITH_ID = "Order not found by ID %S";
    public static final String CUSTOM_MSG_WITH_NAME = "No order found for %s";

    public OrderNotFoundException() {
        super(DEFAULT_MSG);
    }

    public OrderNotFoundException(String name) {
        super(String.format(CUSTOM_MSG_WITH_NAME, name));
    }

    public OrderNotFoundException(long id) {
        super(String.format(CUSTOM_MSG_WITH_ID, id));
    }
}
