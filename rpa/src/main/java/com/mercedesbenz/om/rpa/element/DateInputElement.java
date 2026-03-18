package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import com.mercedesbenz.om.rpa.exception.InvalidData;
import com.mercedesbenz.om.rpa.exception.OrderNotEditable;
import java.time.Duration;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.InvalidElementStateException;

public class DateInputElement extends BaseElement {

  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);
  private final String value;

  public DateInputElement(ElementInputWithStringValue input) {
    super(input.getDriver(), input.getLocator());
    this.value = input.getStringValue();
    super.findElement();
  }

  @Override
  public DateInputElement proceed() {
    try {
      waitUntil(getExpectedConditionForElementToBeClickable(), WAIT_DURATION);
      sendKeysForWebElement(StringUtils.EMPTY);
      clearWebElement();
      sendKeysForWebElement(value);
    } catch (IllegalArgumentException e) {
      handleIllegalArgument();
    } catch (InvalidElementStateException e) {
      throw new OrderNotEditable(value);
    }
    return this;
  }
}
