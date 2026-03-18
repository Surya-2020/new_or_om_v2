package com.mercedesbenz.om.common.exception;

import com.mercedesbenz.om.common.util.LogUtil;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class OrderValidationException extends RuntimeException {

    public static final String DEFAULT_MSG = "Order failed.";
    public static final String CUSTOM_MSG_WITH_DESCRIPTION = "Order failed: %s";

    public OrderValidationException(String description) {
        super(String.format(CUSTOM_MSG_WITH_DESCRIPTION, description));
        LogUtil.logEnd();
    }

    public OrderValidationException() {
        super(String.format(DEFAULT_MSG));
    }

    public OrderValidationException(boolean prefixed, String description) {
        super(prefixed ? String.format(CUSTOM_MSG_WITH_DESCRIPTION, description) : description);
        LogUtil.logEnd();
    }
}
