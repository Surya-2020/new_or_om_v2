package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ELEMENT_WAIT;

import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class Expand extends BaseElement implements RetryableElement {

  private static final Integer CLICK_ATTEMPTS = 4;
  private static final String TRUE = "true";
  private static final String EXPAND_PROPERTY_NAME = "aria-expanded";
  private static final Duration WAIT_DURATION = Duration.ofSeconds(ELEMENT_WAIT);

  public Expand(ElementInputWithoutValue input) {
    super(input.getDriver(), input.getLocator());
    super.findElement();
  }

  @Override
  public Expand proceed() {
    ElementRetryHelper.retry(this);
    return this;
  }

  private boolean isNotExpanded() {
    return !TRUE.equals(getAttributeFor(EXPAND_PROPERTY_NAME));
  }

  @Override
  public int getAttemptsLimit() {
    return CLICK_ATTEMPTS;
  }

  @Override
  public void execute() {
    if (isNotExpanded()) {
      moveToElement();
      clickWebElement();
    }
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
