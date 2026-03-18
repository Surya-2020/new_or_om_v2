package com.mercedesbenz.om.rpa.page;

import com.mercedesbenz.om.rpa.element.ErrorElement;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.util.OmRpaWaits;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@SuperBuilder
public class MenuPage extends BasePage {

  private static final String ERROR_MESSAGE = "errorInfo.errorData.errorIsInfoMessage";
  private static final String OUTAGE_MESSAGE =
      "Wegen einer Störung steht das System derzeit nicht zur Verfügung";
  private static final String COMMISSION_NUMBER_KEY = "commissionNumber";

  public MenuPage proceed() {
    try {
      iterateOverAllConfigElements();
    } catch (TimeoutException baseEx) {
      if (isPresentOnThePage(ERROR_MESSAGE)) {
        throw new IllegalArgumentException(inputValues.get(COMMISSION_NUMBER_KEY)
                                                      .toString());
      }
      if (isPresentOnThePage(OUTAGE_MESSAGE)) {
        throw new ResourceAccessException(OUTAGE_MESSAGE);
      }

      try {
        var errorEl = new ErrorElement(driver, By.xpath(ANY_ERROR_ON_PAGE2));
        String errorElText = errorEl.getText();
        if (StringUtils.isNotEmpty(errorElText)) {
          throw new PageError(errorElText);
        }
        throw baseEx;
      } catch (TimeoutException errorEx) {
        throw baseEx;
      }
    }
    waitSeconds(OmRpaWaits.PAGE_WAIT);
    return this;
  }
}
