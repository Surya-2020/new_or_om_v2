package com.mercedesbenz.om.rpa.container;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class ScreenshotContainerTest {

  @Test
  void should_createScreenshotContainer() {
    // given when
    ScreenshotContainer result = ScreenshotContainer.create();
    // then
    assertNotNull(result);

  }
}
