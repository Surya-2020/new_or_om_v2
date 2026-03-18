package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import com.mercedesbenz.om.rpa.exception.InvalidData;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Keys;

@Slf4j
class InputElement extends BaseElement implements RetryableElement {

  private static final Integer INPUT_ATTEMPTS = 4;
  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);
  private final String value;

  public InputElement(ElementInputWithStringValue input) {
    super(input.getDriver(), input.getLocator());
    this.value = input.getStringValue();
    super.findElement();
  }

  @Override
  public InputElement proceed() {
    ElementRetryHelper.retry(this);
    return this;
  }

  @Override
  public int getAttemptsLimit() {
    return INPUT_ATTEMPTS;
  }

  @Override
  public void execute() {
    if("AGGRESSIVE_DELETE".equals(value)) {
      sendKeysForWebElement(Keys.chord(Keys.CONTROL, "a"));
      sendKeysForWebElement(Keys.DELETE.toString());
    } else {
      clearWebElement();
      sendKeysForWebElement(value);
    }
  }

  @Override
  public void handleWith(Exception exception) {
    if (exception instanceof IllegalArgumentException) {
      handleIllegalArgument();
    }
    try {
      waitUntilAndGet(getExpectedConditionForElementToBeClickable(), WAIT_DURATION);
    } catch (Exception e) {
      logTraceAttemptFailure(e);
    }
  }
}
