package com.mercedesbenz.om.rpa.page;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.ErrorElement;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.loader.ActionDefinition;
import com.mercedesbenz.om.rpa.loader.BaseConfig;
import com.mercedesbenz.om.rpa.loader.ElementDefinition;
import com.mercedesbenz.om.rpa.loader.IterativeElementDefinition;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;

@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class BasePage {

  protected static final String ANY_ERROR_ON_PAGE2 =
      "//div[@class='alert alert--dismissable alert--error']";
  private static final String ORDER_NOT_FOUND = "konnte kein Auftrag gefunden werden.";
  private static final int WAIT_TIME = 1;


  protected Driver driver;
  protected Map<String, Object> inputValues;
  private PageDefinition pageDefinition;
  private ScreenshotContainer container;

  public BasePage proceed(String baseUrl) {
    return proceed(baseUrl, null);
  }

  public void proceedDisplay(String baseUrl) {
    resetUrl(baseUrl);
    iterateOverAllConfigElements();
    driver.waitSeconds(WAIT_TIME);
    if (isPresentOnThePage(ORDER_NOT_FOUND)) {
      throw new PageError("Order wasn't found");
    }
  }

  void iterateOverAllConfigElements() {
    iterateOverAllConfigElements(null);
  }

  private void iterateOverAllConfigElements(Integer index) {
    pageDefinition.getElements()
                  .forEach(e -> handle(index, e));
  }

  private void handle(Integer index, BaseConfig e) {
    if (e instanceof ElementDefinition elementDefinition) {
      elementDefinition.interact(driver, inputValues);
    } else if (e instanceof IterativeElementDefinition elementDefinition
        && nonNull(index)) {
      elementDefinition.interact(driver, index, inputValues);
    } else if (e instanceof ActionDefinition action && nonNull(container)) {
      action.take(driver, container);
    }
  }

  List<BaseConfig> getPageElements() {
    return pageDefinition.getElements();
  }

  String getUrl() {
    return pageDefinition.getUrl();
  }

  void waitSeconds(int seconds) {
    driver.waitSeconds(seconds);
  }

  private void resetUrl(String baseUrl) {
    var pageUrl = pageDefinition.getUrl();
    if (StringUtils.isNotEmpty(pageUrl) && StringUtils.isNotEmpty(baseUrl)) {
      navigate(baseUrl + pageUrl);
    }
  }

  void navigate(String baseUrl) {
    driver.navigate(baseUrl);
  }


  public boolean isPresentOnThePage(String text) {
    return driver.isPresentOnPageSource(text);
  }

  public BasePage proceed(String baseUrl, Integer index) {
    resetUrl(baseUrl);
    try {
      iterateOverAllConfigElements(index);
    } catch (TimeoutException
             | StaleElementReferenceException
             | ElementClickInterceptedException baseEx) {
      try {
        var errorEl = new ErrorElement(driver, By.xpath(ANY_ERROR_ON_PAGE2));
        if (!StringUtils.isEmpty(errorEl.getText())) {
          throw new PageError(errorEl.getText());
        }
        throw baseEx;
      } catch (TimeoutException errorEx) {
        throw baseEx;
      }
    }
    return this;
  }
}
