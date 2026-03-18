package com.mercedesbenz.om.common.exception;

public class DataValidationException extends RuntimeException {
    public static final String MSG = "Stopping processing - missing mandatory field(s) `%s`";

    public DataValidationException(String element) {
        super(String.format(MSG, element));
    }
}
