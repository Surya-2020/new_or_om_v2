package com.mercedesbenz.om.rpa.container;

public interface ScreenshotContainer {

  void addScreenshot(byte[] bytes);

  ScreenshotStorage getStorage(ScreenshotConfig property, String commissionNumber);

  static ScreenshotContainer create() {
    return Container.create();
  }
}
