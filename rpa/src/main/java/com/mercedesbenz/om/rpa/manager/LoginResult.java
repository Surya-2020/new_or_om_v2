package com.mercedesbenz.om.rpa.manager;

public class LoginResult {

  private final boolean value;

  private LoginResult(boolean value) {
    this.value = value;
  }

  static LoginResult createSuccess(){
    return new LoginResult(true);
  }

  static LoginResult createFailure(){
    return new LoginResult(false);
  }

  public boolean isSuccess(){
    return value;
  }

  public boolean isFailure() {
    return !value;
  }
}
