package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends InvalidBearerTokenException {
    public static final String DEFAULT_MSG = "Access denied for user: %s";
    public static final String ACCESSDENIED_MSG = "You cannot access the configuration due to missing permissions.";
    
    public AccessDeniedException(String user) {
        super(String.format(DEFAULT_MSG, user));
    }
    
    public AccessDeniedException() {
        super(ACCESSDENIED_MSG);
    }
}

