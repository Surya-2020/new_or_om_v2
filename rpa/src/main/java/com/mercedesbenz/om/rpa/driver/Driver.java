package com.mercedesbenz.om.rpa.driver;

import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;

public interface Driver {

  void resetWebDriver();

  boolean areCookiesExpired();

  void navigate(String url);

  void waitSeconds(Integer seconds);

  void close();

  byte[] getScreenshot();

  void cleanUp();

  boolean isPresentOnPageSource(String text);

  void waitUntil(ExpectedCondition<?> expectedCondition, Duration waitDuration);

  void waitUntil(ExpectedCondition<?> expectedCondition, Duration waitDuration, Duration interval);

  WebElement findElement(By locator);

  List<WebElement> findElements(By locator);

  List<WebElement> waitUntilAndGetElements(ExpectedCondition<List<WebElement>> expectedCondition,
      Duration waitDuration);

  WebElement waitUntilAndGetElement(ExpectedCondition<WebElement> expectedCondition,
      Duration waitDuration);

  Actions getActions();

  void refreshPage();

  void focus();

  boolean doesTitleContains(String input);

  Credentials provideCredentials(ManagerProperties managerProperties);

  boolean doesSessionRequiresEstablishing();
}
