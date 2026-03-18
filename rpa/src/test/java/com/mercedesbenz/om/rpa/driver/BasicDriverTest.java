package com.mercedesbenz.om.rpa.driver;

import static java.util.Collections.emptySet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.property.CredentialsProvider;
import com.mercedesbenz.om.rpa.property.DriverProperty;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import com.mercedesbenz.om.rpa.script.TestLoggingHelper;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver.Navigation;
import org.openqa.selenium.WebDriver.Options;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.SessionId;
import org.openqa.selenium.support.ui.ExpectedCondition;

class BasicDriverTest {

  private final DriverProperty property = mock(DriverProperty.class);
  private final CredentialsProvider credentialsProvider = mock(CredentialsProvider.class);
  private final RemoteWebDriver remoteWebDriver = mock(RemoteWebDriver.class);


  @Test
  void should_createMaybeUninitializedDriver() {
    // given when
    MaybeUninitializedDriver result = BasicDriver
        .create(property, credentialsProvider);
    // then
    assertNotNull(result);
  }

  @Test
  void should_getInitializedDriver() {
    // given
    MaybeUninitializedDriver maybeUninitializedDriver = BasicDriver
        .create(property, credentialsProvider, remoteWebDriver, Instant.now());
    // when
    Driver result = maybeUninitializedDriver.initialize();
    // then
    assertNotNull(result);
  }

  @Test
  void should_checkDoesSessionRequiresNotEstablishing() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getSessionId()).thenReturn(new SessionId("123"));
    // when
    boolean result = driver.doesSessionRequiresEstablishing();
    // then
    assertFalse(result);
  }

  @Test
  void should_checkDoesSessionRequiresEstablishing_whenSessionIdIsNull() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getSessionId()).thenReturn(null);
    // when
    boolean result = driver.doesSessionRequiresEstablishing();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkDoesSessionRequiresEstablishing_whenWindowIsClosed() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getWindowHandle()).thenThrow(NoSuchWindowException.class);
    // when
    boolean result = driver.doesSessionRequiresEstablishing();
    // then
    assertTrue(result);
  }

  @Test
  void should_provideCredentials() {
    // given
    Driver driver = getDriver();
    ManagerProperties managerProperties = mock(ManagerProperties.class);
    Credentials credentials = mock(Credentials.class);
    when(credentialsProvider.provide(managerProperties)).thenReturn(credentials);
    // when
    Credentials result = driver.provideCredentials(managerProperties);
    // then
    assertNotNull(result);
  }

  @Test
  void should_checkDoesTitleContains() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getTitle()).thenReturn("any");
    // when
    boolean result = driver.doesTitleContains("any");
    // then
    assertTrue(result);
  }

  @Test
  void should_checkDoesTitleNotContains() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getTitle()).thenReturn("any");
    // when
    boolean result = driver.doesTitleContains("notany");
    // then
    assertFalse(result);
  }

  @Test
  void should_focus() {
    // given
    Driver driver = getDriver();
    // when
    driver.focus();
    // then
    verify(remoteWebDriver).switchTo();
  }

  @Test
  void should_refreshPage() {
    // given
    Driver driver = getDriver();
    Navigation navigation = mock(Navigation.class);
    when(remoteWebDriver.navigate()).thenReturn(navigation);
    // when
    driver.refreshPage();
    // then
    verify(navigation).refresh();
  }

  @Test
  void should_getActions() {
    // given
    Driver driver = getDriver();
    // when
    Actions result = driver.getActions();
    // then
    assertNotNull(result);
  }

  @Test
  void should_waitUntilAndGetElement() {
    // given
    Driver driver = getDriver();
    @SuppressWarnings("unchecked")
    ExpectedCondition<WebElement> expectedCondition = mock(ExpectedCondition.class);
    WebElement element = mock(WebElement.class);
    when(expectedCondition.apply(any())).thenReturn(element);
    Duration waitDuration = Duration.ZERO;
    // when
    WebElement result = driver.waitUntilAndGetElement(expectedCondition, waitDuration);
    // then
    assertEquals(element, result);
  }

  @Test
  void should_waitUntilAndGetElements() {
    // given
    Driver driver = getDriver();
    @SuppressWarnings("unchecked")
    ExpectedCondition<List<WebElement>> expectedCondition = mock(ExpectedCondition.class);
    List<WebElement> element = Collections.singletonList(mock(WebElement.class));
    when(expectedCondition.apply(any())).thenReturn(element);
    Duration waitDuration = Duration.ZERO;
    // when
    List<WebElement> result = driver.waitUntilAndGetElements(expectedCondition, waitDuration);
    // then
    assertEquals(element, result);
  }

  @Test
  void should_findElement() {
    // given
    Driver driver = getDriver();
    By locator = By.ById.id("id");
    WebElement webElement = mock(WebElement.class);
    when(remoteWebDriver.findElement(locator)).thenReturn(webElement);
    // when
    WebElement result = driver.findElement(locator);
    // then
    verify(remoteWebDriver).findElement(locator);
    assertEquals(webElement, result);
  }

  @Test
  void should_findElements() {
    // given
    Driver driver = getDriver();
    By locator = By.ById.id("id");
    List<WebElement> webElements = Collections.singletonList(mock(WebElement.class));
    when(remoteWebDriver.findElements(locator)).thenReturn(webElements);
    // when
    List<WebElement> result = driver.findElements(locator);
    // then
    verify(remoteWebDriver).findElements(locator);
    assertEquals(webElements, result);
  }

  @Test
  void should_waitUntilWithInterval() {
    // given
    Driver driver = getDriver();
    @SuppressWarnings("unchecked")
    ExpectedCondition<WebElement> expectedCondition = mock(ExpectedCondition.class);
    Duration waitDuration = Duration.ZERO;
    Duration interval = Duration.ZERO;
    when(expectedCondition.apply(any())).thenReturn(mock(WebElement.class));
    // when
    driver.waitUntil(expectedCondition, waitDuration, interval);
    // then
    verify(expectedCondition).apply(remoteWebDriver);
  }

  @Test
  void should_waitUntil() {
    // given
    Driver driver = getDriver();
    @SuppressWarnings("unchecked")
    ExpectedCondition<WebElement> expectedCondition = mock(ExpectedCondition.class);
    Duration waitDuration = Duration.ZERO;
    when(expectedCondition.apply(any())).thenReturn(mock(WebElement.class));
    // when
    driver.waitUntil(expectedCondition, waitDuration);
    // then
    verify(expectedCondition).apply(remoteWebDriver);
  }

  @Test
  void should_checkIfIsPresentOnPageSource() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getPageSource()).thenReturn("11any11");
    // when
    boolean result = driver.isPresentOnPageSource("any");
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIfIsNotPresentOnPageSource() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getPageSource()).thenReturn("11any11");
    // when
    boolean result = driver.isPresentOnPageSource("aaa");
    // then
    assertFalse(result);
  }

  @Test
  void should_close() {
    // given
    Driver driver = getDriver();
    // when
    driver.close();
    // then
    verify(remoteWebDriver).quit();
  }

  @Test
  void should_doNothing_whenNoSuchSessionExceptionOccursDuringClose() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(BasicDriver.class);
    Driver driver = getDriver();
    doThrow(NoSuchSessionException.class).when(remoteWebDriver)
                                         .quit();
    // when
    driver.close();
    // then
    assertTrue(testLoggingHelper.contains("Unable to quit - No such session"));
  }

  @Test
  void should_getScreenshot() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getCapabilities()).thenReturn(mock(Capabilities.class));
    byte[] screenshot = new byte[0];
    when(remoteWebDriver.getScreenshotAs(any())).thenReturn(screenshot);
    // when
    byte[] result = driver.getScreenshot();
    // then
    assertEquals(screenshot, result);
  }

  @Test
  void should_cleanUp_whenSessionIsShorterThanOneHour() {
    // given
    Driver driver = getDriver();
    when(remoteWebDriver.getSessionId()).thenReturn(new SessionId("123"));
    Options options = mock(Options.class);
    when(remoteWebDriver.manage()).thenReturn(options);
    // when
    driver.cleanUp();
    // then
    verify(options).deleteAllCookies();
  }

  @Test
  void should_cleanUp_whenSessionIsLongerThanOneHour() {
    // given
    Driver driver = getDriver(Instant.now().minus(2, ChronoUnit.HOURS));
    when(remoteWebDriver.getSessionId()).thenReturn(new SessionId("123"));
    // when
    driver.cleanUp();
    // then
    verify(remoteWebDriver).quit();
  }

  @Test
  void should_waitSeconds() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(BasicDriver.class);
    Driver driver = getDriver();
    // when
    driver.waitSeconds(0);
    // then
    assertTrue(testLoggingHelper.contains("Waited for 0 seconds"));
  }

  @Test
  void should_navigate() {
    // given
    Driver driver = getDriver();
    String url = "url";
    // when
    driver.navigate(url);
    // then
    verify(remoteWebDriver).get(url);
  }

  @Test
  void should_checkAreCookiesNotExpired() {
    // given
    Driver driver = getDriver();
    Options options = mock(Options.class);
    when(remoteWebDriver.manage()).thenReturn(options);
    when(options.getCookies()).thenReturn(emptySet());
    // when
    boolean result = driver.areCookiesExpired();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkAreCookiesExpired() {
    // given
    Driver driver = getDriver();
    Options options = mock(Options.class);
    when(remoteWebDriver.manage()).thenReturn(options);
    when(options.getCookies()).thenReturn(null);
    // when
    boolean result = driver.areCookiesExpired();
    // then
    assertTrue(result);
  }


  private Driver getDriver() {
    return getDriver(Instant.now());
  }

  private Driver getDriver(Instant sessionInitTimestamp) {
    return BasicDriver
        .create(property, credentialsProvider, remoteWebDriver, sessionInitTimestamp)
        .initialize();
  }
}
