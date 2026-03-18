package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import java.time.Duration;

public class CommissionNumElement extends BaseElement {

  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);
  private static final int AFTER_SUCCESSFUL_EXECUTION_WAIT_TIME = 5;
  private final String value;

  public CommissionNumElement(ElementInputWithStringValue input) {
    super(input.getDriver(), input.getLocator());
    this.value = input.getStringValue();
    super.findElement();
  }

  @Override
  public CommissionNumElement proceed() {
    try {
      waitUntil(getExpectedConditionForElementToBeClickable(), WAIT_DURATION);
      clearWebElement();
      sendKeysForWebElement(value);
    } catch (IllegalArgumentException e) {
      handleIllegalArgument();
    }
    waitFor(AFTER_SUCCESSFUL_EXECUTION_WAIT_TIME);
    return this;
  }
}
