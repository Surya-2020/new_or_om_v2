package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.UNAUTHORIZED, reason = "Contact administrator")
public class UserUnauthorizedException extends AccessDeniedException {

    public static final String DEFAULT_MSG = "Access forbidden";

    public UserUnauthorizedException(String msg) {
        super(msg);
    }

    public UserUnauthorizedException() {
        super(DEFAULT_MSG);
    }
}
