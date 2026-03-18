package com.mercedesbenz.om.rpa.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Actions;

class RightClickableElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    RightClickElement rightClickElement = new RightClickElement(input);
    Actions actions = mock(Actions.class);
    when(driver.getActions()).thenReturn(actions);
    when(actions.contextClick(rightClickElement.getWebElement())).thenReturn(actions);
    // when
    RightClickElement result = rightClickElement.proceed();
    // then
    verify(driver).getActions();
    verify(actions).contextClick(rightClickElement.getWebElement());
    verify(actions).perform();
    assertEquals(rightClickElement, result);
  }

  @Test
  void should_proceedWithRetriesAndFail() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    RightClickElement rightClickElement = new RightClickElement(input);
    Actions actions = mock(Actions.class);
    when(driver.getActions()).thenReturn(actions);
    // when
    RightClickElement result = rightClickElement.proceed();
    // then
    verify(driver, times(4)).getActions();
    verify(actions, times(4)).contextClick(rightClickElement.getWebElement());
    assertEquals(rightClickElement, result);
  }
}
