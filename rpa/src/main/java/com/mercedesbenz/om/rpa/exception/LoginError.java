package com.mercedesbenz.om.rpa.exception;

public class LoginError extends RuntimeException {

  public static final String MSG = "Did not manage to login to Afab.";

  public LoginError() {
    super(MSG);
  }

}
