package com.mercedesbenz.om.rpa.element;

import org.openqa.selenium.By;

interface RetryableElement {

  int getAttemptsLimit();

  void execute();

  By getLocator();

  void logAttemptFailure();

  void handleWith(Exception e);
}
