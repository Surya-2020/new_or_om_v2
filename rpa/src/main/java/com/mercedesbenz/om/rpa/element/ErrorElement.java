package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class ErrorElement extends BaseElement {

  private static final int ONE_SIZE = 1;
  private static final int SECOND_ELEMENT_INDEX = 1;
  private final List<WebElement> elements;

  public ErrorElement(Driver driver, By locator) {
    super(driver, locator);
    super.findElement();
    // TODO why duplication
    elements = driver.findElements(locator);
  }

  @Override
  public ErrorElement proceed() {
    return this;
  }

  public String getText() {
    if (isOneElementOnElementList()) {
      return getWebElementText();
    } else if (areMoreElementsThanOneOnElementList()) {
      return getWebElementFromList().getText();
    } else {
      return null;
    }
  }

  private WebElement getWebElementFromList() {
    return elements.get(SECOND_ELEMENT_INDEX);
  }

  private boolean areMoreElementsThanOneOnElementList() {
    return elements.size() > ONE_SIZE;
  }

  private boolean isOneElementOnElementList() {
    return elements.size() == ONE_SIZE;
  }
}
