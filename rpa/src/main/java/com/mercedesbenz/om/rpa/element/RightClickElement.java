package com.mercedesbenz.om.rpa.element;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RightClickElement extends BaseElement {

  private static final Integer ATTEMPTS = 4;

  public RightClickElement(ElementInputWithoutValue input) {
    super(input.getDriver(), input.getLocator());
    super.findElement();
  }

  @Override
  @SneakyThrows
  public RightClickElement proceed() {
    ElementRetryHelper.retry(
        ATTEMPTS,
        () -> getActions().contextClick(getWebElement())
                          .perform(),
        e -> log.trace("Failed to right click element", e));

    return this;
  }
}
