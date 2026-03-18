package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

@Slf4j
class ClickIfAvailableElement extends BaseElement {

  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);

  private ClickIfAvailableElement(Driver driver, By locator) {
    super(driver, locator);
  }

  static ClickIfAvailableElement create(ElementInput input) {
    ClickIfAvailableElement element = new ClickIfAvailableElement(input.getDriver(),
        input.getLocator());
    try {
      element.findElement();
    } catch (Exception e) {
      log.info("Element not found", e);
    }
    return element;
  }

  @Override
  public ClickIfAvailableElement proceed() {
    try {
      waitUntil(getExpectedConditionForPresenceOfElementLocated(), WAIT_DURATION);
      clickWebElement();
    } catch (Exception e) {
      logTraceElementNotFund(e);
    }
    return this;
  }
}
