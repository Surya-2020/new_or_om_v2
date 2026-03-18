package com.mercedesbenz.om.rpa.element;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;

@ExtendWith(MockitoExtension.class)
class BaseElementTest {

  @Mock
  private By locator;
  @Mock
  private Driver driver;
  @Mock
  private WebElement webElement;
  @Mock
  private List<WebElement> webElements;

  @Test
  void should_findElementAtFirstTry() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    // when
    baseElement.findElement();
    // then
    verify(driver).waitUntil(any(), eq(Duration.ofSeconds(3)));
    assertEquals(webElement, baseElement.getWebElement());
  }

  @Test
  void should_findElementAtThirdTry() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .doNothing()
        .when(driver)
        .waitUntil(any(), any());
    when(driver.findElement(locator)).thenReturn(webElement);
    // when
    baseElement.findElement();
    // then
    verify(driver, times(3)).waitUntil(any(), eq(Duration.ofSeconds(3)));
    assertEquals(webElement, baseElement.getWebElement());
  }

  @Test
  void should_notFindElementWhenNumberOfTriesWasExceeded() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .when(driver)
        .waitUntil(any(), any());
    // when then
    assertThrows(RuntimeException.class, baseElement::findElement);
    verify(driver, times(3)).waitUntil(any(), eq(Duration.ofSeconds(3)));
  }


  @Test
  void should_findElementsAtFirstTry() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.waitUntilAndGetElements(any(), any())).thenReturn(webElements);
    // when
    baseElement.findElements();
    // then
    verify(driver).waitUntilAndGetElements(any(), eq(Duration.ofSeconds(3)));
    assertEquals(webElements, baseElement.getWebElements());
  }

  @Test
  void should_findElementsAtThirdTry() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .doReturn(webElements)
        .when(driver)
        .waitUntilAndGetElements(any(), any());
    // when
    baseElement.findElements();
    // then
    verify(driver, times(3)).waitUntilAndGetElements(any(), eq(Duration.ofSeconds(3)));
    assertEquals(webElements, baseElement.getWebElements());
  }

  @Test
  void should_notFindElementsWhenNumberOfTriesWasExceeded() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .doThrow(RuntimeException.class)
        .when(driver)
        .waitUntilAndGetElements(any(), any());
    // when then
    assertThrows(RuntimeException.class, baseElement::findElements);
    verify(driver, times(3)).waitUntilAndGetElements(any(), eq(Duration.ofSeconds(3)));
  }

  @Test
  void should_waitUntilAndGet() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    ExpectedCondition<WebElement> expectedCondition = mock(ExpectedCondition.class);
    Duration waitDuration = Duration.ofSeconds(1);
    when(driver.waitUntilAndGetElement(expectedCondition, waitDuration)).thenReturn(webElement);
    // when
    WebElement result = baseElement.waitUntilAndGet(expectedCondition, waitDuration);
    // then
    assertEquals(webElement, result);
    verify(driver).waitUntilAndGetElement(expectedCondition, waitDuration);
  }

  @Test
  void should_getElements() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElements(any())).thenReturn(webElements);
    // when
    List<WebElement> result = baseElement.getElements();
    // then
    assertEquals(webElements, result);
    verify(driver).findElements(locator);
  }

  @Test
  void should_getActions() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    // when
    baseElement.getActions();
    // then
    verify(driver).getActions();
  }

  @Test
  void should_getWebElementText() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    String text = "text";
    when(webElement.getText()).thenReturn(text);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    // when
    String result = baseElement.getWebElementText();
    // then
    verify(driver).findElement(locator);
    assertEquals(text, result);
  }

  @Test
  void should_clickWebElement() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    // when
    baseElement.clickWebElement();
    // then
    verify(webElement).click();
  }

  @Test
  void should_waitFor() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    // when
    baseElement.waitFor(1);
    // then
    verify(driver).waitSeconds(1);
  }

  @Test
  void should_getWebElementsText() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.waitUntilAndGetElements(any(), any())).thenReturn(
        Collections.singletonList(webElement));
    when(webElement.getText()).thenReturn("text");
    baseElement.findElements();
    // when
    List<String> result = baseElement.getWebElementsText();
    // then
    assertThat(result).containsExactly("text");
  }

  @Test
  void should_checkAreWebElementsNonNull() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.waitUntilAndGetElements(any(), any())).thenReturn(webElements);
    baseElement.findElements();
    // when
    boolean result = baseElement.areWebElementsNonNull();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkSsWebElementNonNull() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    // when
    boolean result = baseElement.areWebElementsNonNull();
    // then
    assertFalse(result);
  }


  @Test
  void should_checkIsWebElementNull() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    // when
    boolean result = baseElement.isWebElementNonNull();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkAreWebElementsNull() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    // when
    boolean result = baseElement.isWebElementNonNull();
    // then
    assertFalse(result);
  }

  @Test
  void should_clearWebElement() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    // when
    baseElement.clearWebElement();
    // then
    verify(webElement).clear();
  }

  @Test
  void should_moveToElement() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    Actions actions = mock(Actions.class);
    when(driver.getActions()).thenReturn(actions);
    // when
    baseElement.moveToElement();
    // then
    verify(actions).moveToElement(webElement);
    verify(actions).perform();
  }

  @Test
  void should_sendKeysForWebElement() {
    // given
    TestBaseElement baseElement = new TestBaseElement(driver, locator);
    when(driver.findElement(locator)).thenReturn(webElement);
    baseElement.findElement();
    String input = "input";
    // when
    baseElement.sendKeysForWebElement(input);
    // then
    verify(webElement).sendKeys(input);

  }

  private static class TestBaseElement extends BaseElement {

    public TestBaseElement(Driver driver, By locator) {
      super(driver, locator);
    }

    @Override
    public BaseElement proceed() {
      return null;
    }
  }
}
