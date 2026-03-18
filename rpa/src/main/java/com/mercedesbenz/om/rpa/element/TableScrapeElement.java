package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Map;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

@Slf4j
public class TableScrapeElement extends BaseElement implements ScrapeType {

  private final String value;
  @Getter
  private Map.Entry<String, Object> data;


  private TableScrapeElement(Driver driver, By locator, String value) {
    super(driver, locator);
    this.value = value;
  }

  static TableScrapeElement create(ElementInputWithStringValue input) {
    TableScrapeElement tableScrapeElement = new TableScrapeElement(input.getDriver(),
        input.getLocator(), input.getStringValue());
    tableScrapeElement.findElements();
    return tableScrapeElement;
  }

  @Override
  public TableScrapeElement proceed() {
    Collection<String> listOfCodes = getWebElementsText();
    try {
      data = new AbstractMap.SimpleEntry<>(value, listOfCodes);
    } catch (IllegalArgumentException e) {
      handleIllegalArgument();
    }
    return this;
  }

}
