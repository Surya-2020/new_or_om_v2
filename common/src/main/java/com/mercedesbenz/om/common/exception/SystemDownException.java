package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class SystemDownException extends InvalidBearerTokenException {

    public SystemDownException(String message) {
        super(message);
    }

}

