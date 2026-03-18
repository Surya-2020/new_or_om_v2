package com.mercedesbenz.om.rpa.exception;

public class OrderNotEditable extends ElementInteractionException {

  public static final String DESCRIPTION = "Order in afab is not editable - could not insert %s";

  public OrderNotEditable(String value) {
    super(String.format(DESCRIPTION, value));
  }

}
