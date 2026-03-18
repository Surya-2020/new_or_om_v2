package com.mercedesbenz.om.common.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PriceProtectionDuplicateValidationException extends RuntimeException {
  public static final String CUSTOM_MSG_WITH_ID = "Duplicate values found. Please provide unique values.";

  public PriceProtectionDuplicateValidationException() {
    super(String.format(CUSTOM_MSG_WITH_ID));
  }
}

