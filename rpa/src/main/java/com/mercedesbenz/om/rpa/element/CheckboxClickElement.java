package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

@Slf4j
class CheckboxClickElement extends BaseElement implements RetryableElement {

  private static final Integer CLICK_ATTEMPTS = 4;
  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);

  private CheckboxClickElement(Driver driver, By locator) {
    super(driver, locator);
  }

  static CheckboxClickElement create(ElementInputWithoutValue input) {
    CheckboxClickElement element = new CheckboxClickElement(input.getDriver(),
        input.getLocator());
    element.findElement();
    return element;
  }

  @Override
  public CheckboxClickElement proceed() {
    ElementRetryHelper.retry(this);
    return this;
  }


  public void clickWebElementUsingAction() {
    getActions()
        .moveToElement(getWebElement())
        .click()
        .build()
        .perform();
  }

  @Override
  public int getAttemptsLimit() {
    return CLICK_ATTEMPTS;
  }

  @Override
  public void execute() {
    clickWebElementUsingAction();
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
