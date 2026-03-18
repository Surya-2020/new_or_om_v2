package com.mercedesbenz.om.rpa.manager;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import java.util.Map;

public interface PageProcessingInput {

  String getCommissionNumber();

  ScreenshotContainer getContainer();

  Map<String, Object> getInputData();


}
