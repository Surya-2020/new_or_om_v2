package com.mercedesbenz.om.rpa.page;

import com.mercedesbenz.om.rpa.loader.BaseConfig;
import com.mercedesbenz.om.rpa.loader.ElementDefinition;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@SuperBuilder
public class LoginPage extends BasePage {

  private static final String PASSWORD_CONFIG_NAME = "password";
  private static final String USERNAME_CONFIG_NAME = "username";
  private static final int WAIT_TIME_AFTER_ELEMENT_HANDLING = 1;
  private Credentials credentials;

  private static ElementDefinition map(BaseConfig e) {
    return (ElementDefinition) e;
  }

  public LoginPage proceed() {
    resetUrl();
    try {
      performLogin();
    } catch (Exception e) {
      log.info("Could not login", e);
    }
    return this;
  }

  protected void resetUrl() {
    var pageUrl = getUrl();
    if (StringUtils.isNotEmpty(pageUrl)) {
      navigate(pageUrl);
    }
  }

  private void performLogin() {
    getPageElements()
        .forEach(this::handle);
  }

  private void handle(BaseConfig e) {
    focus();
    map(e).interact(driver, getValueForInput(e));
    focus();
    waitSeconds(WAIT_TIME_AFTER_ELEMENT_HANDLING);
  }

  private void focus() {
    driver.focus();
  }

  private String getValueForInput(BaseConfig e) {
    return switch (e.getName()) {
      case USERNAME_CONFIG_NAME -> credentials.getUsername();
      case PASSWORD_CONFIG_NAME -> credentials.getPassword();
      default -> StringUtils.EMPTY;
    };
  }

  public void navigateAndWaitFor(int wait) {
    resetUrl();
    driver.waitSeconds(wait);
  }
}
