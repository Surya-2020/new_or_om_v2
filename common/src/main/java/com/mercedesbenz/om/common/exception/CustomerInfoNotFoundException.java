package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class CustomerInfoNotFoundException extends RuntimeException {

  public static final String DEFAULT_MSG = "Customer Info not found";
  public static final String CUSTOM_MSG_WITH_ID = "Customer Info not found for ID %S";

  public CustomerInfoNotFoundException() {
    super(DEFAULT_MSG);
  }

  public CustomerInfoNotFoundException(long id) {
    super(String.format(CUSTOM_MSG_WITH_ID, id));
  }

	public CustomerInfoNotFoundException(String customerInfoErrorMsg) {
		super(customerInfoErrorMsg);
	}
}
