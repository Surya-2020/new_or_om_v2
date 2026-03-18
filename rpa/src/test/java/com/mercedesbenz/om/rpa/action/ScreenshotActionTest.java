package com.mercedesbenz.om.rpa.action;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ScreenshotActionTest {

  @Test
  void should_takeAction() {
    // given
    Driver driver = mock(Driver.class);
    ScreenshotContainer container = mock(ScreenshotContainer.class);
    ScreenshotAction screenshotAction = new ScreenshotAction(driver, container);
    byte[] screenshot = "screenshot".getBytes(StandardCharsets.UTF_8);
    when(driver.getScreenshot()).thenReturn(screenshot);
    // when
    screenshotAction.take();
    // then
    verify(driver).getScreenshot();
    verify(container).addScreenshot(screenshot);
  }
}
