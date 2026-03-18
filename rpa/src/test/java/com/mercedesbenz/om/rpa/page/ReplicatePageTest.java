package com.mercedesbenz.om.rpa.page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.BaseElement;
import com.mercedesbenz.om.rpa.element.ScrapeElement;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.loader.ActionDefinition;
import com.mercedesbenz.om.rpa.loader.ElementDefinition;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

class ReplicatePageTest {

  private static ReplicatePage getReplicatePageFor(PageDefinition pageDefinition, Driver driver) {
    return ReplicatePage.builder()
                        .pageDefinition(pageDefinition)
                        .driver(driver)
                        .inputValues(Map.of("commissionNumber", "1234"))
                        .build();
  }

  private static Stream<Arguments> provideNonNullElementFlags() {
    return Stream.of(
        Arguments.of(true, true),
        Arguments.of(false, true),
        Arguments.of(true, false)

    );
  }

  @Test
  void should_proceedWithMenuPage_whenElementIsNotElementDefinition() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    ActionDefinition elementDefinition = mock(ActionDefinition.class);
    BaseElement baseElement = mock(BaseElement.class);
    when(pageDefinition.getElements()).thenReturn(List.of(elementDefinition));
    when(baseElement.isWebElementNonNull()).thenReturn(true);
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when
    ReplicatePage result = replicatePage.proceed();
    // then
    assertEquals(replicatePage, result);
    verify(pageDefinition).getElements();
    verify(baseElement, never()).proceed();
  }

  @Test
  void should_proceedWithMenuPage_whenElementIsElementDefinitionButNotScrape() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    ElementDefinition elementDefinition = mock(ElementDefinition.class);
    BaseElement baseElement = mock(BaseElement.class);
    when(elementDefinition.getValue()).thenReturn("something");
    when(elementDefinition.getBaseElement(any(), any())).thenReturn(baseElement);
    when(pageDefinition.getElements()).thenReturn(List.of(elementDefinition));
    when(baseElement.isWebElementNonNull()).thenReturn(true);
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when
    ReplicatePage result = replicatePage.proceed();
    // then
    assertEquals(replicatePage, result);
    verify(pageDefinition).getElements();
    verify(baseElement).proceed();
  }

  @ParameterizedTest
  @MethodSource("provideNonNullElementFlags")
  void should_proceedWithMenuPage_whenElementIsScrape(boolean areWebElementsNonNull,
      boolean isWebElementNonNull) {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    ElementDefinition elementDefinition = mock(ElementDefinition.class);
    ScrapeElement scrapeElement = mock(ScrapeElement.class);
    when(elementDefinition.getValue()).thenReturn("something");
    when(elementDefinition.getBaseElement(any(), any())).thenReturn(scrapeElement);
    when(pageDefinition.getElements()).thenReturn(List.of(elementDefinition));
    when(scrapeElement.isWebElementNonNull()).thenReturn(isWebElementNonNull);
    when(scrapeElement.areWebElementsNonNull()).thenReturn(areWebElementsNonNull);
    when(scrapeElement.getData()).thenReturn(new AbstractMap.SimpleEntry<>("key", "value"));
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when
    ReplicatePage result = replicatePage.proceed();
    // then
    assertEquals(replicatePage, result);
    verify(pageDefinition).getElements();
    verify(scrapeElement).proceed();
    verify(scrapeElement).getData();

    assertThat(result.getAccumulator()
                     .values()).containsExactly("value");
  }

  @Test
  void should_proceedWithMenuPage_whenElementIsScrapeButWebElementsAreNull() {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    ElementDefinition elementDefinition = mock(ElementDefinition.class);
    ScrapeElement scrapeElement = mock(ScrapeElement.class);
    when(elementDefinition.getValue()).thenReturn("something");
    when(elementDefinition.getBaseElement(any(), any())).thenReturn(scrapeElement);
    when(pageDefinition.getElements()).thenReturn(List.of(elementDefinition));
    when(scrapeElement.isWebElementNonNull()).thenReturn(false);
    when(scrapeElement.areWebElementsNonNull()).thenReturn(false);
    when(scrapeElement.getData()).thenReturn(new AbstractMap.SimpleEntry<>("key", "value"));
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when
    ReplicatePage result = replicatePage.proceed();
    // then
    assertEquals(replicatePage, result);
    verify(pageDefinition).getElements();
    verify(scrapeElement, never()).proceed();
    verify(scrapeElement, never()).getData();
    assertThat(result.getAccumulator()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(classes = {
      TimeoutException.class,
      StaleElementReferenceException.class,
      ElementClickInterceptedException.class
  })
  void should_handleWithException_whenErrorElementMessageIsEmpty(Class<? extends Throwable> clazz) {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    when(pageDefinition.getElements()).thenThrow(clazz);
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when then
    Throwable result = assertThrows(clazz, replicatePage::proceed);
    verify(pageDefinition).getElements();
    assertEquals(clazz, result.getClass());
  }

  @ParameterizedTest
  @ValueSource(classes = {
      TimeoutException.class,
      StaleElementReferenceException.class,
      ElementClickInterceptedException.class
  })
  void should_handleWithException_whenErrorElementMessageIsNotEmpty(
      Class<? extends Throwable> clazz) {
    // given
    PageDefinition pageDefinition = mock(PageDefinition.class);
    Driver driver = mock(Driver.class);
    WebElement webElement = mock(WebElement.class);
    when(driver.findElement(any())).thenReturn(webElement);
    when(driver.findElements(any())).thenReturn(List.of(webElement));
    when(pageDefinition.getElements()).thenThrow(clazz);
    when(webElement.getText()).thenReturn("errorText");
    ReplicatePage replicatePage = getReplicatePageFor(pageDefinition, driver);
    // when then
    PageError result = assertThrows(PageError.class, replicatePage::proceed);
    verify(pageDefinition).getElements();
    assertEquals("Error on the page: `errorText`", result.getMessage());
  }
}
