package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

@Slf4j
class ClickableElement extends BaseElement implements RetryableElement {

  private static final Integer CLICK_ATTEMPTS = 4;
  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);

  private ClickableElement(Driver driver, By locator) {
    super(driver, locator);
  }

  static ClickableElement create(ElementInputWithoutValue input) {
    ClickableElement element = new ClickableElement(input.getDriver(), input.getLocator());
    element.findElement();
    return element;
  }

  @Override
  public ClickableElement proceed() {
    ElementRetryHelper.retry(this);
    return this;
  }

  @Override
  public int getAttemptsLimit() {
    return CLICK_ATTEMPTS;
  }

  @Override
  public void execute() {
    clickWebElement();
  }

  @Override
  public void handleWith(Exception exception) {
    try {
      waitUntilAndGet(getExpectedConditionForElementToBeClickable(), WAIT_DURATION);
    } catch (Exception e) {
      logTraceAttemptFailure(e);
    }
  }
}
