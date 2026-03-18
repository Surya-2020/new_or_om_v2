package com.mercedesbenz.om.common.exception;

import java.util.List;
import java.util.stream.Collectors;

public class ABHInvalidApprovalNumberException extends RuntimeException {
    public static final String CUSTOM_MSG_WITH_ID = "Invalid GC Approval Number provided for Abh Scope IDs:%s";

    public ABHInvalidApprovalNumberException(List<Long> abhScopeIds) {
        super(String.format(CUSTOM_MSG_WITH_ID, abhScopeIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","))));
    }
}
