package com.mercedesbenz.om.rpa.element;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.ElementInteractionException;
import com.mercedesbenz.om.rpa.exception.InvalidData;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.xml.sax.Locator;

class InputElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithStringValue input = ElementInput.createFor(driver, mock(By.class), "value");
    InputElement inputElement = new InputElement(input);
    when(driver.findElement(any())).thenReturn(webElement);
    inputElement.findElement();

    // when
    InputElement result = inputElement.proceed();

    // then
    assertNotNull(result);
    assertEquals(inputElement, result);
    verify(webElement).clear();
    verify(webElement).sendKeys("value");
  }

  @Test
  void should_failWithoutRetry_whenInputHasInvalidData() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithStringValue input = ElementInput.createFor(driver, mock(By.class), "value");
    InputElement inputElement = new InputElement(input);
    when(driver.findElement(any())).thenReturn(webElement);
    doThrow(IllegalArgumentException.class).when(webElement)
                                           .sendKeys("value");
    inputElement.findElement();

    // when then
    assertThrows(InvalidData.class, inputElement::proceed);
    verify(webElement).clear();
    verify(webElement).sendKeys("value");
  }

  @Test
  void should_proceedWithRetriesAndFail() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithStringValue input = ElementInput.createFor(driver, mock(By.class),
        mock(Locator.class));
    InputElement inputElement = new InputElement(input);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.waitUntilAndGetElement(any(), any())).thenReturn(webElement);
    doThrow(RuntimeException.class).when(webElement)
                                   .clear();
    inputElement.findElement();

    // when then
    assertThrows(ElementInteractionException.class, inputElement::proceed);
    verify(webElement, times(4)).clear();
  }

  @Test
  void should_proceedWithRetriesAndFail_whenTwoExceptionsOccurs() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInputWithStringValue input = ElementInput.createFor(driver, mock(By.class),
        mock(Locator.class));
    InputElement inputElement = new InputElement(input);
    when(driver.findElement(any())).thenReturn(webElement);
    doThrow(RuntimeException.class).when(webElement)
                                   .clear();
    when(driver.waitUntilAndGetElement(any(), any())).thenThrow(new IllegalArgumentException());
    inputElement.findElement();

    // when then
    assertThrows(ElementInteractionException.class, inputElement::proceed);
    verify(webElement, times(4)).clear();
  }
}
