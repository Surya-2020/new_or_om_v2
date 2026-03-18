package com.mercedesbenz.om.common.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PriceProtectionOverlappingValidationException extends RuntimeException {
  public static final String CUSTOM_MSG_WITH_ID = "Price Protection period is overlapping with existing entry";

  public PriceProtectionOverlappingValidationException() {
    super(String.format(CUSTOM_MSG_WITH_ID));
  }
}

