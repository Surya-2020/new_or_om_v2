package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import org.openqa.selenium.By;

public enum ElementType {
  INPUT(InputElement::new),
  CLICK(ClickableElement::create),
  CHECKBOX_CLICK(CheckboxClickElement::create),
  RIGHT_CLICK(RightClickElement::new),
  TABLE_INPUT(TableInputElement::new),
  DOUBLE_CLICK(DoubleClickElement::new),
  SCRAPE(ScrapeElement::create),
  TABLE_SCRAPE(TableScrapeElement::create),
  LOGIN_CLICK(LoginClickElement::new),
  COMMISSION_NUM_INPUT(CommissionNumElement::new),
  DATE_INPUT(DateInputElement::new),
  CLICK_IF_AVAILABLE(ClickIfAvailableElement::create),
  EXPAND(Expand::new);
  private final ElementCreationFunction elementCreationFunction;

  ElementType(ElementCreationFunction elementCreationFunction) {
    this.elementCreationFunction = elementCreationFunction;
  }

  public BaseElement getElement(Driver driver, By locator, Object value) {
    return elementCreationFunction.get(ElementInput.createFor(driver, locator, value));
  }
}
