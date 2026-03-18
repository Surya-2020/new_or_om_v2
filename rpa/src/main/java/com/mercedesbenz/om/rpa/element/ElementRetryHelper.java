package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.exception.ElementInteractionException;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class ElementRetryHelper {

  private ElementRetryHelper() {
  }

  static void retry(int attemptsLimit, Runnable interaction, Consumer<Exception> exceptionHandler) {
    int attempt = 1;
    do {
      try {
        interaction.run();
        break;
      } catch (Exception e) {
        if (attempt++ == attemptsLimit) {
          exceptionHandler.accept(e);
        }
      }
    } while (attempt <= attemptsLimit);
  }

  static void retry(RetryableElement retryableElement) {
    int attempt = 1;
    do {
      try {
        retryableElement.execute();
        break;
      } catch (Exception e) {
        if (attempt == retryableElement.getAttemptsLimit()) {
          retryableElement.logAttemptFailure();
          throw new ElementInteractionException(e);
        }
        retryableElement.handleWith(e);
        attempt++;
      }
    } while (attempt <= retryableElement.getAttemptsLimit());
  }
}
