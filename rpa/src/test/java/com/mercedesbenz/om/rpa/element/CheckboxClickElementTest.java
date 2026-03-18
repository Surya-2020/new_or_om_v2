package com.mercedesbenz.om.rpa.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.ElementInteractionException;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Action;
import org.openqa.selenium.interactions.Actions;

class CheckboxClickElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    CheckboxClickElement checkboxClickElement = CheckboxClickElement.create(input);
    Actions actions = mock(Actions.class);
    Action action = mock(Action.class);
    when(driver.getActions()).thenReturn(actions);
    when(actions.moveToElement(any())).thenReturn(actions);
    when(actions.click()).thenReturn(actions);
    when(actions.build()).thenReturn(action);

    // when
    CheckboxClickElement result = checkboxClickElement.proceed();

    // then
    assertNotNull(result);
    assertEquals(checkboxClickElement, result);
    verify(driver).getActions();
    verify(actions).moveToElement(checkboxClickElement.getWebElement());
    verify(actions).click();
    verify(actions).build();
    verify(action).perform();
  }

  @Test
  void should_proceedWithRetriesAndFail() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    CheckboxClickElement checkboxClickElement = CheckboxClickElement.create(input);
    Actions actions = mock(Actions.class);
    Action action = mock(Action.class);
    when(driver.getActions()).thenReturn(actions);
    when(actions.moveToElement(any())).thenReturn(actions);
    when(actions.click()).thenReturn(actions);
    when(actions.build()).thenReturn(action);
    doThrow(new RuntimeException()).when(action)
                                   .perform();

    // when then
    assertThrows(ElementInteractionException.class, checkboxClickElement::proceed);
    verify(driver, times(4)).getActions();
    verify(actions, times(4)).moveToElement(checkboxClickElement.getWebElement());
    verify(actions, times(4)).click();
    verify(actions, times(4)).build();
    verify(action, times(4)).perform();
  }

  @Test
  void should_proceedWithRetriesAndFail_whenTwoExceptionsOccurs() {
    // given
    Driver driver = mock(Driver.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    CheckboxClickElement checkboxClickElement = CheckboxClickElement.create(input);
    Actions actions = mock(Actions.class);
    Action action = mock(Action.class);
    when(driver.getActions()).thenReturn(actions);
    when(actions.moveToElement(any())).thenReturn(actions);
    when(actions.click()).thenReturn(actions);
    when(actions.build()).thenReturn(action);
    doThrow(new RuntimeException()).when(action)
                                   .perform();
    when(driver.waitUntilAndGetElement(any(), any())).thenThrow(new IllegalArgumentException());

    // when then
    assertThrows(ElementInteractionException.class, checkboxClickElement::proceed);
    verify(driver, times(4)).getActions();
    verify(actions, times(4)).moveToElement(checkboxClickElement.getWebElement());
    verify(actions, times(4)).click();
    verify(actions, times(4)).build();
    verify(action, times(4)).perform();
  }
}
