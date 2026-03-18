package com.mercedesbenz.om.rpa.manager;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

class LoginConstants {

  static final String SUCCESSFUL_LOGIN_TITLE = "LOGINSUCCESS";
  static final ExpectedCondition<Boolean> FIRST_CHECK_LOGIN_CONDITIONS =
      ExpectedConditions.or(
          ExpectedConditions.presenceOfElementLocated(By.id("pleaseWaitUntilAppLoaded")),
          ExpectedConditions.titleContains("Mercedes-Benz Group AG")
      );
  static final ExpectedCondition<Boolean> SECOND_CHECK_LOGIN_CONDITIONS =
      ExpectedConditions.or(
          ExpectedConditions.titleContains(SUCCESSFUL_LOGIN_TITLE),
          ExpectedConditions.urlContains("welcome")
      );

  private LoginConstants() {
  }
}
