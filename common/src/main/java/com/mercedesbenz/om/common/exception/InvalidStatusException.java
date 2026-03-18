package com.mercedesbenz.om.common.exception;

public class InvalidStatusException extends RuntimeException {
    public static final String MSG = "Stopping processing - `%s` has wrong status for replication";

    public InvalidStatusException(String element) {
        super(String.format(MSG, element));
    }
}
