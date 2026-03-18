package com.mercedesbenz.om.rpa.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.springframework.web.client.ResourceAccessException;

class MenuPageTest {

  private static final String OUTAGE_MESSAGE =
      "Wegen einer Störung steht das System derzeit nicht zur Verfügung";

  private static MenuPage getMenuPageFor(PageDefinition pageDefinition, Driver driver) {
    return MenuPage.builder()
                   .pageDefinition(pageDefinition)
                   .driver(driver)
                   .inputValues(Map.of("commissionNumber", "1234"))
                   .build();
  }

  @Test
  void should_proceedWithMenuPage() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    MenuPage menuPage = getMenuPageFor(pageDefinition, driver);
    // when
    MenuPage result = menuPage.proceed();
    // then
    assertEquals(menuPage, result);
    verify(pageDefinition).getElements();
    verify(driver).waitSeconds(3);
  }

  @Test
  void should_handleTimeout_whenErrorMessageExists() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    MenuPage menuPage = getMenuPageFor(pageDefinition, driver);
    when(pageDefinition.getElements()).thenThrow(TimeoutException.class);
    when(driver.isPresentOnPageSource("errorInfo.errorData.errorIsInfoMessage")).thenReturn(true);
    // when then
    IllegalArgumentException result = assertThrows(IllegalArgumentException.class,
        menuPage::proceed);
    assertEquals("1234", result.getMessage());
  }

  @Test
  void should_handleTimeout_whenOutageMessageExists() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    MenuPage menuPage = getMenuPageFor(pageDefinition, driver);
    when(pageDefinition.getElements()).thenThrow(TimeoutException.class);
    when(driver.isPresentOnPageSource(OUTAGE_MESSAGE)).thenReturn(true);
    // when then
    ResourceAccessException result = assertThrows(ResourceAccessException.class, menuPage::proceed);
    assertEquals(OUTAGE_MESSAGE, result.getMessage());
  }

  @Test
  void should_handleTimeout_whenNoneOfMessagesExistsAndThereIsNoErrorText() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    MenuPage menuPage = getMenuPageFor(pageDefinition, driver);
    when(pageDefinition.getElements()).thenThrow(TimeoutException.class);
    when(driver.isPresentOnPageSource(any())).thenReturn(false);
    WebElement webElement = mock(WebElement.class);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.findElements(any())).thenReturn(List.of(webElement));
    when(webElement.getText()).thenReturn("");
    // when then
    assertThrows(TimeoutException.class, menuPage::proceed);
  }

  @Test
  void should_handleTimeout_whenNoneOfMessagesExistsButThereIsErrorText() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    MenuPage menuPage = getMenuPageFor(pageDefinition, driver);
    when(pageDefinition.getElements()).thenThrow(TimeoutException.class);
    when(driver.isPresentOnPageSource(any())).thenReturn(false);
    WebElement webElement = mock(WebElement.class);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.findElements(any())).thenReturn(List.of(webElement));
    when(webElement.getText()).thenReturn("text");
    // when then
    PageError result = assertThrows(PageError.class, menuPage::proceed);
    assertEquals("Error on the page: `text`", result.getMessage());
  }
}
