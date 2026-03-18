package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class OrderRequestValidationInvalidException extends RuntimeException {

  private static final String DEFAULT_MSG = "Please contact your key account manager";

  public OrderRequestValidationInvalidException() {
    super(DEFAULT_MSG);
  }
}
