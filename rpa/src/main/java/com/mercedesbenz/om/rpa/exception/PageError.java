package com.mercedesbenz.om.rpa.exception;

public class PageError extends RuntimeException {

  public static final String MSG = "Error on the page: `%s`";

  public PageError(String errorText) {
    super(String.format(MSG, errorText));
  }
}
