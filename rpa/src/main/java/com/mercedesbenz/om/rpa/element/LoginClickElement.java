package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.TimeoutException;

@Slf4j
public class LoginClickElement extends BaseElement {

  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);

  public LoginClickElement(ElementInputWithoutValue input) {
    super(input.getDriver(), input.getLocator());
    try {
      super.findElement();
    } catch (TimeoutException e) {
      log.error("Login button {} was not found", getLocator());
    }
  }

  @Override
  public LoginClickElement proceed() {
    try {
      waitUntil(getExpectedConditionForElementToBeClickable(), WAIT_DURATION);
      clickWebElement();
    } catch (TimeoutException ignored) {
      log.trace("Login element {} was not found", getLocator());
    }
    return this;
  }
}
