package com.mercedesbenz.om.rpa.element;

import static java.util.Objects.isNull;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.AbstractMap;
import java.util.Map;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

@Slf4j
public class ScrapeElement extends BaseElement implements ScrapeType {

  private final String value;

  // TODO change to map
  @Getter
  private Map.Entry<String, Object> data;

  private ScrapeElement(Driver driver, By locator, String value) {
    super(driver, locator);
    this.value = value;
  }

  static ScrapeElement create(ElementInputWithStringValue input) {
    By locator = input.getLocator();
    ScrapeElement scrapeElement = new ScrapeElement(input.getDriver(), locator,
        input.getStringValue());

    try {
      scrapeElement.findElement();
    } catch (TimeoutException e) {
      log.error("{} was not found", locator);
    }
    return scrapeElement;

  }

  @Override
  public ScrapeElement proceed() {
    try {
      var elementsValue = getWebElement().getAttribute("value");
      if (isNull(elementsValue)) {
        elementsValue = getWebElementText();
      }
      data = new AbstractMap.SimpleEntry<>(value, elementsValue);
    } catch (IllegalArgumentException e) {
      handleIllegalArgument();
    } catch (TimeoutException e) {
      log.warn("{} was not found", getLocator(), e);
    }
    return this;
  }
}
