package com.mercedesbenz.om.rpa.action;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;

public interface ActionCreationFunction {

  Action get(Driver driver, ScreenshotContainer container);
}
