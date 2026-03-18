package com.mercedesbenz.om.common.exception;

import java.util.List;

public class DuplicateSteeringCodesFoundException extends RuntimeException {
    public static final String CUSTOM_MSG_WITH_ID = "Duplicate code%s found: %s";

    public DuplicateSteeringCodesFoundException(List<String> duplicateCodes) {
        super(String.format(CUSTOM_MSG_WITH_ID, duplicateCodes.size() == 1 ? "" : "s", String.join(",", duplicateCodes)));
    }
}
