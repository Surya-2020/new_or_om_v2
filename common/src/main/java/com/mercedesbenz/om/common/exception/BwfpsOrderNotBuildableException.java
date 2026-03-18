package com.mercedesbenz.om.common.exception;

import com.mercedesbenz.om.common.dto.request.ApiV1BwfpsOrderRequest;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@Getter
@ResponseStatus(value = HttpStatus.OK)
public class BwfpsOrderNotBuildableException extends RuntimeException {

    public static final String DEFAULT_MSG = "Order is not buildable";
    private final ApiV1BwfpsOrderRequest body;

    public BwfpsOrderNotBuildableException(ApiV1BwfpsOrderRequest body) {
        super(DEFAULT_MSG);
        this.body = body;
        LogUtil.logEnd();
    }
}
