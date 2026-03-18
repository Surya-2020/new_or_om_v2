package com.mercedesbenz.om.rpa.action;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;

public enum ActionType {
  SCREENSHOT(ScreenshotAction::new);

  private final ActionCreationFunction actionCreationFunction;

  ActionType(ActionCreationFunction actionCreationFunction) {
    this.actionCreationFunction = actionCreationFunction;
  }

  public Action getAction(Driver driver, ScreenshotContainer container) {
    return actionCreationFunction.get(driver, container);
  }
}
