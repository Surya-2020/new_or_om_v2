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
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.xml.sax.Locator;

class ExpandTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    Actions actions = mock(Actions.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    Expand expand = new Expand(input);
    when(driver.getActions()).thenReturn(actions);
    when(driver.findElement(any())).thenReturn(webElement);
    when(webElement.getAttribute(any())).thenReturn("false")
                                        .thenReturn("true");
    expand.findElement();

    // when
    Expand result = expand.proceed();

    // then
    assertNotNull(result);
    assertEquals(expand, result);
    verify(actions).moveToElement(expand.getWebElement());
    verify(webElement).click();
  }

  @Test
  void should_proceedWithRetriesAndFail() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    Actions actions = mock(Actions.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class),
        mock(Locator.class));
    Expand expand = new Expand(input);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.waitUntilAndGetElement(any(), any())).thenReturn(webElement);
    when(driver.getActions()).thenReturn(actions);
    doThrow(RuntimeException.class).when(webElement)
                                   .click();
    expand.findElement();

    // when then
    assertThrows(RuntimeException.class, expand::proceed);
    verify(actions, times(4)).moveToElement(expand.getWebElement());
    verify(webElement, times(4)).click();
    verify(driver, times(3)).waitUntilAndGetElement(any(), any());
  }

  @Test
  void should_proceedWithRetriesAndFail_whenTwoExceptionsOccurs() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    Actions actions = mock(Actions.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class),
        mock(Locator.class));
    Expand expand = new Expand(input);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.getActions()).thenReturn(actions);
    doThrow(RuntimeException.class).when(webElement)
                                   .click();
    when(driver.waitUntilAndGetElement(any(), any())).thenThrow(new IllegalArgumentException());
    expand.findElement();

    // when then
    assertThrows(RuntimeException.class, expand::proceed);
    verify(actions, times(4)).moveToElement(expand.getWebElement());
    verify(webElement, times(4)).click();
    verify(driver, times(3)).waitUntilAndGetElement(any(), any());
  }
}
