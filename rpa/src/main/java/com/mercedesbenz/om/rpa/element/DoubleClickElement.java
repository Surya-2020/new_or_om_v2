package com.mercedesbenz.om.rpa.element;

public class DoubleClickElement extends BaseElement {

  private static final int AFTER_SUCCESSFUL_EXECUTION_WAIT_TIME = 5;

  public DoubleClickElement(ElementInputWithoutValue input) {
    super(input.getDriver(), input.getLocator());
    super.findElement();
  }

  @Override
  public DoubleClickElement proceed() {
    getActions().doubleClick(getWebElement())
                .perform();
    waitFor(AFTER_SUCCESSFUL_EXECUTION_WAIT_TIME);
    return this;
  }
}
