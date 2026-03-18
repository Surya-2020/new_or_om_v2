package com.mercedesbenz.om.rpa.element;

import static com.mercedesbenz.om.rpa.util.OmRpaWaits.ATTEMPTS_TO_SEARCH_ELEMENT;
import static com.mercedesbenz.om.rpa.util.OmRpaWaits.FIND_ELEMENT;
import static java.util.Objects.nonNull;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.InvalidData;
import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

@Slf4j
public abstract class BaseElement {

  private static final Duration WAIT_DURATION = Duration.ofSeconds(FIND_ELEMENT);
  @Getter
  private final By locator;
  private final Driver driver;
  @Getter
  private WebElement webElement;
  @Getter
  private List<WebElement> webElements;

  protected BaseElement(Driver driver, By locator) {
    this.driver = driver;
    this.locator = locator;
  }

  public void findElement() {
    for (int attempt = 1; attempt <= ATTEMPTS_TO_SEARCH_ELEMENT; attempt++) {
      try {
        ExpectedCondition<Boolean> expectedCondition =
            ExpectedConditions.or(
                getExpectedConditionForPresenceOfElementLocated(),
                ExpectedConditions.visibilityOfElementLocated(locator));
        waitUntil(expectedCondition, WAIT_DURATION);
        webElement = getElement();
        break;
      } catch (Exception e) {
        logNotFoundElement(attempt);
        if (attempt == ATTEMPTS_TO_SEARCH_ELEMENT) {
          throw e;
        }
      }
    }
  }


  void findElements() {
    for (int attempt = 1; attempt <= ATTEMPTS_TO_SEARCH_ELEMENT; attempt++) {
      try {
        ExpectedCondition<List<WebElement>> expectedCondition =
            ExpectedConditions.visibilityOfAllElementsLocatedBy(locator);
        webElements = driver.waitUntilAndGetElements(expectedCondition, WAIT_DURATION);
        break;
      } catch (Exception e) {
        logNotFoundElement(attempt);
        if (attempt == ATTEMPTS_TO_SEARCH_ELEMENT) {
          throw e;
        }
      }
    }
  }

  private void logNotFoundElement(int attempt) {
    log.warn("Didn't find the element {}, attempts left {}", locator,
        ATTEMPTS_TO_SEARCH_ELEMENT - attempt);
  }

  protected void waitUntil(ExpectedCondition<?> expectedCondition, Duration waitDuration) {
    driver.waitUntil(expectedCondition, waitDuration);
  }

  public WebElement waitUntilAndGet(
      ExpectedCondition<WebElement> expectedCondition, Duration waitDuration) {
    webElement = driver.waitUntilAndGetElement(expectedCondition, waitDuration);
    return webElement;
  }

  private WebElement getElement() {
    return driver.findElement(locator);
  }

  protected List<WebElement> getElements() {
    return driver.findElements(locator);
  }

  protected Actions getActions() {
    return driver.getActions();
  }

  public abstract BaseElement proceed();

  protected String getWebElementText() {
    return webElement.getText();
  }

  protected void clickWebElement() {
    webElement.click();
  }

  protected void moveToElement() {
    Actions actions = getActions();
    actions.moveToElement(webElement);
    actions.perform();
  }

  protected void clearWebElement() {
    webElement.clear();
  }

  protected void sendKeysForWebElement(String input) {
    webElement.sendKeys(input);
  }

  public boolean isWebElementNonNull() {
    return nonNull(webElement);
  }

  public boolean areWebElementsNonNull() {
    return nonNull(webElements);
  }

  protected List<String> getWebElementsText() {
    return webElements.stream()
                      .map(WebElement::getText)
                      .toList();
  }

  protected void waitFor(int input) {
    driver.waitSeconds(input);
  }

  protected void logTraceAttemptFailure(Exception e2) {
    log.trace("Click attempt: {}", getWebElement(), e2);
  }

  public void logAttemptFailure() {
    log.trace("Click attempt: {}", getWebElement());
  }

  protected ExpectedCondition<WebElement> getExpectedConditionForElementToBeClickable() {
    return ExpectedConditions.elementToBeClickable(locator);
  }

  protected ExpectedCondition<WebElement> getExpectedConditionForPresenceOfElementLocated() {
    return ExpectedConditions.presenceOfElementLocated(locator);
  }

  protected String getAttributeFor(String expandPropertyName) {
    return webElement.getAttribute(expandPropertyName);
  }

  protected void logTraceElementNotFund(Exception e) {
    log.trace("Element {} was not found", locator, e);
  }

  protected void handleIllegalArgument() {
    throw new InvalidData(
        locator.toString(),
        "Element wasn't filled. Check if its named the correctly in yaml config");
  }
}
