package com.mercedesbenz.om.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@Getter
@ResponseStatus(HttpStatus.OK)
public class BwfpsEcktypeNotFoundException extends RuntimeException {
  public BwfpsEcktypeNotFoundException() {
    super();
  }

}