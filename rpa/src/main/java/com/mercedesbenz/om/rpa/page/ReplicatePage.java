package com.mercedesbenz.om.rpa.page;

import com.mercedesbenz.om.rpa.element.BaseElement;
import com.mercedesbenz.om.rpa.element.ErrorElement;
import com.mercedesbenz.om.rpa.element.ScrapeType;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.loader.BaseConfig;
import com.mercedesbenz.om.rpa.loader.ElementDefinition;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;

@Slf4j
@SuperBuilder
@Getter
public class ReplicatePage extends BasePage {

  private static final By ERROR_XPATH = By.xpath(ANY_ERROR_ON_PAGE2);

  @Default
  private Map<String, Object> accumulator = new HashMap<>();

  public ReplicatePage proceed() {
    try {
      getPageElements().forEach(this::handleElement);
    } catch (TimeoutException
             | StaleElementReferenceException
             | ElementClickInterceptedException baseEx) {
      try {
        String text = new ErrorElement(driver, ERROR_XPATH).getText();
        if (StringUtils.isNotEmpty(text)) {
          throw new PageError(text);
        }
        throw baseEx;
      } catch (TimeoutException errorEx) {
        throw baseEx;
      }
    }
    return this;
  }

  private void handleElement(BaseConfig e) {
    if (e instanceof ElementDefinition elementDefinition) {
      String elDefValue = elementDefinition.getValue();
      Object inputValue = inputValues.getOrDefault(elDefValue, elDefValue);
      BaseElement baseElement = elementDefinition.getBaseElement(driver, inputValue);

      if (baseElement.isWebElementNonNull() || baseElement.areWebElementsNonNull()) {
        baseElement.proceed();
        if (baseElement instanceof ScrapeType scrape) {
          Entry<String, Object> data = scrape.getData();
          accumulator.put(data.getKey(), data.getValue());
        }
      }
    }
  }
}
