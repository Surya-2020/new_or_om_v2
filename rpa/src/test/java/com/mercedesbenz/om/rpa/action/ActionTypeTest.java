package com.mercedesbenz.om.rpa.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import org.junit.jupiter.api.Test;

class ActionTypeTest {

  @Test
  void should_checkNumberOfDefinedActionTypes() {
    // given when
    ActionType[] result = ActionType.values();
    // then
    assertEquals(1, result.length);
  }

  @Test
  void should_getAction() {
    // given
    ScreenshotContainer container = mock(ScreenshotContainer.class);
    Driver driver = mock(Driver.class);
    // when
    Action result = ActionType.SCREENSHOT.getAction(driver, container);
    // then
    assertNotNull(result);
    assertEquals(ScreenshotAction.class, result.getClass());

  }
}
