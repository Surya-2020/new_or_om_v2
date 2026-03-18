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
import org.openqa.selenium.WebElement;
import org.xml.sax.Locator;

class ClickableElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithoutValue input = ElementInput.createFor(driver, mock(By.class), null);
    ClickableElement clickableElement = ClickableElement.create(input);
    when(driver.findElement(any())).thenReturn(webElement);
    clickableElement.findElement();

    // when
    ClickableElement result = clickableElement.proceed();

    // then
    assertNotNull(result);
    assertEquals(clickableElement, result);
    verify(webElement).click();
  }

  @Test
  void should_proceedWithRetriesAndFail() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithoutValue input = ElementInput
        .createFor(driver, mock(By.class), mock(Locator.class));
    ClickableElement clickableElement = ClickableElement.create(input);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.waitUntilAndGetElement(any(), any())).thenReturn(webElement);
    clickableElement.findElement();
    doThrow(RuntimeException.class).when(webElement)
                                   .click();

    // when then
    assertThrows(ElementInteractionException.class, clickableElement::proceed);
    verify(webElement, times(4)).click();
  }

  @Test
  void should_proceedWithRetriesAndFail_whenTwoExceptionsOccurs() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithoutValue input = ElementInput
        .createFor(driver, mock(By.class), mock(Locator.class));
    ClickableElement clickableElement = ClickableElement.create(input);
    when(driver.findElement(any())).thenReturn(webElement);
    clickableElement.findElement();
    doThrow(RuntimeException.class).when(webElement)
                                   .click();
    when(driver.waitUntilAndGetElement(any(), any())).thenThrow(new IllegalArgumentException());

    // when then
    assertThrows(ElementInteractionException.class, clickableElement::proceed);
    verify(webElement, times(4)).click();
  }
}
