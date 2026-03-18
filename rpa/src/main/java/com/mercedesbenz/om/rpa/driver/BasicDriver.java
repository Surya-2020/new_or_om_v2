package com.mercedesbenz.om.rpa.driver;

import static java.util.Objects.isNull;

import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.property.CredentialsProvider;
import com.mercedesbenz.om.rpa.property.DriverProperty;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import com.mercedesbenz.om.rpa.util.OmRpaWaits;
import java.net.URL;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.SessionId;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

@Slf4j
class BasicDriver implements AutoCloseable, Driver, MaybeUninitializedDriver {

  private static final long ONE_HOUR = 3600L;
  private static final String TEX_INTERNET_COOKIE_NAME = "TEX_INTERNET";
  private final DriverProperty driverProperty;
  private final CredentialsProvider credentialsProvider;
  private RemoteWebDriver webDriver;
  private Instant sessionInitTimestamp;


  private BasicDriver(
      DriverProperty driverProperty,
      Instant sessionInitTimestamp,
      CredentialsProvider credentialsProvider) {
    this.driverProperty = driverProperty;
    this.sessionInitTimestamp = sessionInitTimestamp;
    this.credentialsProvider = credentialsProvider;
  }

  static MaybeUninitializedDriver create(DriverProperty property,
      CredentialsProvider credentialsProvider) {
    return new BasicDriver(property, Instant.now(), credentialsProvider);
  }

  static MaybeUninitializedDriver create(
      DriverProperty property,
      CredentialsProvider credentialsProvider,
      RemoteWebDriver webDriver,
      Instant initTimestamp) {
    BasicDriver driver = new BasicDriver(property, initTimestamp, credentialsProvider);
    driver.webDriver = webDriver;
    return driver;
  }

  private static RemoteWebDriver buildWebDriver(DriverProperty property) {
    ChromeOptions options = getChromeOptions(property);
    RemoteWebDriver createdWebDriver = getWebDriver(options, property);

    log.info("New session is initialized with id={}", createdWebDriver.getSessionId());
    return createdWebDriver;
  }

  @SneakyThrows
  private static RemoteWebDriver getWebDriver(ChromeOptions options, DriverProperty property) {
    //var webDriver = new ChromeDriver(options);
    var webDriver = new RemoteWebDriver(new URL(property.getUrl()), options, false);
    webDriver
        .manage()
        .timeouts()
        .implicitlyWait(Duration.ofSeconds(OmRpaWaits.IMPLICIT))
        .scriptTimeout(Duration.ofSeconds(OmRpaWaits.IMPLICIT));
    return webDriver;
  }

  private static ChromeOptions getChromeOptions(DriverProperty property) {
    ChromeOptions chromeOptions = new ChromeOptions();
    chromeOptions.addArguments(property.getOptions());
    chromeOptions.setPageLoadStrategy(PageLoadStrategy.NONE);

    if (property.isProxyAvailable()) {
      chromeOptions.addArguments(property.getProxyOption());
    }
    return chromeOptions;
  }

  private static boolean isSessionLongerThanOneHour(long sessionDurationInSeconds) {
    return sessionDurationInSeconds > ONE_HOUR;
  }

  private static long convertSecondsToMinutes(long sessionDurationInSeconds) {
    return sessionDurationInSeconds / 60;
  }

  private boolean windowIsClosed() {
    try {
      this.webDriver.getWindowHandle();
    } catch (NoSuchWindowException e) {
      return true;
    }
    return false;
  }

  @Override
  public void resetWebDriver() {
    log.info("Driver {} reset attempt", this);
    try {
      close();
    } catch (NoSuchWindowException e) {
      log.warn("Could not quit the driver");
    }
    this.webDriver = buildWebDriver(driverProperty);
    this.sessionInitTimestamp = Instant.now();
  }

  @Override
  public boolean areCookiesExpired() {
    return isNull(webDriver.manage()
                           .getCookieNamed(TEX_INTERNET_COOKIE_NAME));
  }

  @Override
  public void navigate(String url) {
    webDriver.get(url);
  }

  @Override
  @SneakyThrows
  public void waitSeconds(Integer seconds) {
    Thread.sleep(seconds * 1000L);
    log.trace("Waited for {} seconds", seconds);
  }

  @Override
  public void close() {
    try {
      log.info("Session with id={} will be closed", webDriver.getSessionId());
      webDriver.quit();
    } catch (NoSuchSessionException e) {
      log.info("Unable to quit - No such session");
    }
  }

  @Override
  public byte[] getScreenshot() {
    WebDriver augmentedDriver = new Augmenter().augment(webDriver);
    return ((TakesScreenshot) augmentedDriver).getScreenshotAs(OutputType.BYTES);
  }

  private SessionId getSessionId() {
    return webDriver.getSessionId();
  }

  @Override
  public void cleanUp() {
    long sessionDurationInSeconds = Duration.between(sessionInitTimestamp, Instant.now())
                                            .getSeconds();
    log.info("Session (id={}) last for: {}",
        webDriver.getSessionId(), convertSecondsToMinutes(sessionDurationInSeconds));
    if (isSessionLongerThanOneHour(sessionDurationInSeconds)) {
      close();
    } else {
      webDriver.manage()
               .deleteAllCookies();
    }
  }

  @Override
  public boolean isPresentOnPageSource(String text) {
    return webDriver.getPageSource()
                    .contains(text);
  }

  @Override
  public void waitUntil(ExpectedCondition<?> expectedCondition, Duration waitDuration) {
    new WebDriverWait(webDriver, waitDuration).until(expectedCondition);
  }

  @Override
  public void waitUntil(
      ExpectedCondition<?> expectedCondition, Duration waitDuration, Duration interval) {
    new WebDriverWait(webDriver, waitDuration).pollingEvery(interval)
                                              .until(expectedCondition);
  }

  @Override
  public WebElement findElement(By locator) {
    return webDriver.findElement(locator);
  }

  @Override
  public List<WebElement> findElements(By locator) {
    return webDriver.findElements(locator);
  }

  @Override
  public List<WebElement> waitUntilAndGetElements(
      ExpectedCondition<List<WebElement>> expectedCondition, Duration waitDuration) {
    return new WebDriverWait(webDriver, waitDuration).until(expectedCondition);
  }

  @Override
  public WebElement waitUntilAndGetElement(
      ExpectedCondition<WebElement> expectedCondition, Duration waitDuration) {
    return new WebDriverWait(webDriver, waitDuration).until(expectedCondition);
  }

  @Override
  public Actions getActions() {
    return new Actions(webDriver);
  }

  @Override
  public void refreshPage() {
    webDriver.navigate()
             .refresh();
  }

  @Override
  public void focus() {
    webDriver.switchTo();
  }

  @Override
  public boolean doesTitleContains(String input) {
    return StringUtils.contains(webDriver.getTitle(), input);
  }

  @Override
  public Credentials provideCredentials(ManagerProperties managerProperties) {
    return credentialsProvider.provide(managerProperties);
  }

  @Override
  public boolean doesSessionRequiresEstablishing() {
    return windowIsClosed()
        || isNull(getSessionId());
  }

  @Override
  public Driver initialize() {
    if (isNull(webDriver)) {
      this.webDriver = buildWebDriver(driverProperty);
      log.info("Web driver has been initialized.");
    }
    return this;
  }
}
