package com.mercedesbenz.om.rpa.exception;

public class ElementInteractionException extends RuntimeException {

  public ElementInteractionException(String message) {
    super(message);
  }

  public ElementInteractionException(Throwable cause) {
    super(cause);
  }

  public ElementInteractionException(String message, Throwable cause) {
    super(message, cause);
  }

}
