package com.mercedesbenz.om.rpa.loader;


import java.util.function.Function;
import org.openqa.selenium.By;

public enum SelectorType {
  ID(By::id),
  XPATH(By::xpath);

  private final Function<String, By> locatorProvider;

  SelectorType(Function<String, By> locatorProvider) {
    this.locatorProvider = locatorProvider;
  }

  public By getLocator(String value) {
    return locatorProvider.apply(value);
  }
}
