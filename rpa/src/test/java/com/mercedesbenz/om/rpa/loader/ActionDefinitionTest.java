package com.mercedesbenz.om.rpa.loader;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.action.Action;
import com.mercedesbenz.om.rpa.action.ActionType;
import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import org.junit.jupiter.api.Test;

class ActionDefinitionTest {

  @Test
  void should_takeAction() {
    // given
    ActionType actionType = mock(ActionType.class);
    ActionDefinition actionDefinition = new ActionDefinition(actionType);
    Driver driver = mock(Driver.class);
    ScreenshotContainer screenshotContainer = mock(ScreenshotContainer.class);
    Action action = mock(Action.class);
    when(actionType.getAction(driver, screenshotContainer)).thenReturn(action);
    // when
    actionDefinition.take(driver, screenshotContainer);
    // then
    verify(actionType).getAction(driver, screenshotContainer);
    verify(action).take();
  }
}
