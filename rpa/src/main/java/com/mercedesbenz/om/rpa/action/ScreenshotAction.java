package com.mercedesbenz.om.rpa.action;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import lombok.SneakyThrows;

record ScreenshotAction(Driver driver, ScreenshotContainer container) implements Action {

  @SneakyThrows
  @Override
  public void take() {
    container.addScreenshot(driver.getScreenshot());
  }
}
