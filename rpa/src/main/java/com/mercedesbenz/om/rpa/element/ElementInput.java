package com.mercedesbenz.om.rpa.element;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.List;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;


class ElementInput implements ElementInputWithoutValue, ElementInputWithStringValue,
    ElementInputWithListValue {

  @Getter
  private final Driver driver;
  @Getter
  private final By locator;
  private final Object value;


  private ElementInput(Driver driver, By locator, Object value) {
    this.driver = driver;
    this.locator = locator;
    this.value = value;
  }

  public static ElementInput createFor(Driver driver, By locator, Object value) {
    return new ElementInput(driver, locator, value);
  }


  @Override
  public List<String> getListValue() {
    return (List<String>) value;
  }

  @Override
  public String getStringValue() {
    return nonNull(value)
        ? value.toString()
        : StringUtils.EMPTY;
  }

}
