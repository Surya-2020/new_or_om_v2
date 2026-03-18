package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidPagination extends RuntimeException {

    public static final String DEFAULT_MSG = "Pagination Structure is not correct";

    public InvalidPagination() {
        super(DEFAULT_MSG);
    }
}
