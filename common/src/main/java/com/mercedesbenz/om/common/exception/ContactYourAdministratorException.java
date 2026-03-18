package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class ContactYourAdministratorException extends RuntimeException {

    public static final String DEFAULT_MSG = "Please contact your administrator";

    public ContactYourAdministratorException() {
        super(DEFAULT_MSG);
    }

}
