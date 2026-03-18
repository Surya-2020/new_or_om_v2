package com.mercedesbenz.om.rpa.manager;

import static com.mercedesbenz.om.rpa.manager.LoginConstants.FIRST_CHECK_LOGIN_CONDITIONS;
import static com.mercedesbenz.om.rpa.manager.LoginConstants.SECOND_CHECK_LOGIN_CONDITIONS;
import static com.mercedesbenz.om.rpa.manager.LoginConstants.SUCCESSFUL_LOGIN_TITLE;
import static com.mercedesbenz.om.rpa.util.OmRpaWaits.LOGIN_ATTEMPTS;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.exception.LoginError;
import com.mercedesbenz.om.rpa.loader.PageDefinition;
import com.mercedesbenz.om.rpa.page.LoginPage;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.NoSuchSessionException;

@Slf4j
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginManager {

  private static final int TWO_SECONDS = 2;
  private final ManagerProperties managerProperties;
  private final Driver driver;
  private final ConfigPages configPages;
  @Builder.Default
  private int waitDurationValue = 15;
  @Builder.Default
  private int waitIntervalValue = 4;

  public void prepareSession() {

    try {
      if (driver.doesSessionRequiresEstablishing()) {
        log.info("New session establish");
        resetAndLogIn();
      } else if (driver.areCookiesExpired() && logIn().isFailure()) {
        handleLoginProblem();
      } else {
        log.info("Driver is ready to use");
      }
    } catch (NoSuchSessionException e) {
      log.info("Session does not exists");
      resetAndLogIn();
    }
  }

  private void resetAndLogIn() {
    driver.resetWebDriver();
    if (logIn().isFailure()) {
      handleLoginProblem();
    }
  }


  LoginResult logIn() {
    log.info("Trying to login");
    for (int i = 0; i < LOGIN_ATTEMPTS; i++) {
      try {
        executeLoginProcess();
        log.info("Logged in to AFAB");
        return LoginResult.createSuccess();
      } catch (Exception e) {
        log.info("Exception occurred during login loop", e);
        driver.refreshPage();
      }
    }
    return LoginResult.createFailure();
  }

  private void handleLoginProblem() {
    log.error("Could not log in to afab. Check if afab is available.");
    throw new LoginError();
  }

  private void executeLoginProcess() {

    LoginPage loginPage = getLoginPage();
    loginPage.navigateAndWaitFor(TWO_SECONDS);

    if (hasSuccessfulTitle()) {
      return;
    }

    loginPage.proceed();
    Duration waitDuration = Duration.ofSeconds(waitDurationValue);
    Duration waitInterval = Duration.ofSeconds(waitIntervalValue);
    Runnable firstCheck = () -> driver.waitUntil(FIRST_CHECK_LOGIN_CONDITIONS, waitDuration);
    Runnable secondCheck = () -> driver
        .waitUntil(SECOND_CHECK_LOGIN_CONDITIONS, waitDuration, waitInterval);
    if (isLoginSuccessful(firstCheck) || isLoginSuccessful(secondCheck)) {
      return;
    }

    checkLoginResult();
  }

  private void checkLoginResult() {
    if (!hasSuccessfulTitle()) {
      throw new LoginError();
    }
  }

  private boolean hasSuccessfulTitle() {
    return driver.doesTitleContains(SUCCESSFUL_LOGIN_TITLE);
  }


  private boolean hasIndicatorOfSuccessfulLogin() {
    return driver.isPresentOnPageSource("Sales Order Fulfillment");
  }

  private boolean isLoginSuccessful(Runnable check) {
    boolean isSuccess = false;
    int attempt = 0;
    do {
      try {
        attempt++;
        check.run();
        break;
      } catch (Exception e) {
        if (attempt < LOGIN_ATTEMPTS) {
          isSuccess = hasIndicatorOfSuccessfulLogin();
        }
      }
    } while (!isSuccess && attempt < LOGIN_ATTEMPTS);
    return isSuccess;
  }

  private String getUrl() {
    return managerProperties.getUrl();
  }

  private LoginPage getLoginPage() {
    PageDefinition loginPageDefinition = configPages.getLoginPage();
    loginPageDefinition.setUrl(getUrl());
    return LoginPage.builder()
                    .driver(driver)
                    .pageDefinition(loginPageDefinition)
                    .credentials(getCredentials())
                    .build();
  }

  private Credentials getCredentials() {
    return driver.provideCredentials(managerProperties);
  }
}
