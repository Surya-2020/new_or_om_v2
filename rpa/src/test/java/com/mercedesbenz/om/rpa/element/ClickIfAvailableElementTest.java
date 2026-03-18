package com.mercedesbenz.om.rpa.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

class ClickIfAvailableElementTest {

  @Test
  void should_proceed() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInput input = ElementInput.createFor(driver, mock(By.class), null);
    ClickIfAvailableElement clickIfAvailableElement = ClickIfAvailableElement.create(input);
    when(driver.findElement(any())).thenReturn(webElement);
    clickIfAvailableElement.findElement();

    // when
    ClickIfAvailableElement result = clickIfAvailableElement.proceed();

    // then
    assertNotNull(result);
    assertEquals(clickIfAvailableElement, result);
    verify(webElement).click();
  }

  @Test
  void should_handleExceptionDuringProceed() {
    // given
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    ElementInput input = ElementInput.createFor(driver, mock(By.class), null);
    ClickIfAvailableElement clickIfAvailableElement = ClickIfAvailableElement.create(input);
    when(driver.findElement(any())).thenReturn(webElement);
    doThrow(RuntimeException.class).when(webElement)
                                   .click();
    clickIfAvailableElement.findElement();

    // when
    ClickIfAvailableElement result = clickIfAvailableElement.proceed();

    // then
    assertNotNull(result);
    assertEquals(clickIfAvailableElement, result);
    verify(webElement).click();
  }

  @Test
  void should_handleExceptionDuringCreation() {
    // given
    Driver driver = mock(Driver.class);
    ElementInput input = ElementInput.createFor(driver, mock(By.class), null);
    when(driver.findElement(any())).thenThrow(RuntimeException.class);
    //when
    ClickIfAvailableElement result = ClickIfAvailableElement.create(input);
    //then
    assertNotNull(result);
  }
}
