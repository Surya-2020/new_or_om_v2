package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.exception.LoginError;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.LoginManager;
import com.mercedesbenz.om.rpa.manager.PageProcessingInput;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

@Slf4j
@Builder
public class ScriptExecutables implements PageProcessingInput {

  @NonNull
  private LoginManager loginManager;
  @NonNull
  private BaseManager baseManager;
  @NonNull
  private AfabInput afabInput;
  @Getter
  @NonNull
  @Builder.Default
  private ScreenshotContainer container = ScreenshotContainer.create();

  public Logger getLogger() {
    return log;
  }

  public void executeLogging(StepLoggingFunction startLoggingFunction) {
    startLoggingFunction.log(log, afabInput);
  }

  public void pauseAndWait(Integer secondsToWait) {
    baseManager.pauseAndWait(secondsToWait);
  }

  public void processPage(String stepName) {
    baseManager.processPage(stepName, this);
  }

  public void processPageIteratively(String pageDefinitionName, String iterationLimitName) {
    int limit = afabInput.getIterationLimitFor(iterationLimitName);
    for (int i = 0; i < limit; i++) {
      baseManager.processIndexBasedPage(pageDefinitionName, i, this);
    }
  }

  public void processPageIteratively(String pageDefinitionName, String startIndexName,
      String iterationLimitName) {
    int start = afabInput.getStartIndexFor(startIndexName);
    int limit = afabInput.getIterationLimitFor(iterationLimitName);
    int loopLimit = start + limit;
    for (int i = start; i < loopLimit; i++) {
      baseManager.processIndexBasedPage(pageDefinitionName, i, this);
    }
  }

  public void processIndexBasedPage(String pageDefinitionName, String indexName) {
    int index = afabInput.getIndexFor(indexName);
    baseManager.processIndexBasedPage(pageDefinitionName, index, this);

  }

  public void processNewOrderInfoPage(String stepName) {
    baseManager.processNewOrderInfoPage(stepName, this);
  }

  public void checkIfNeedsToConfirmTheData(String stepName) {
    baseManager.checkIfNeedsToConfirmTheData(stepName, this);
  }


  public boolean isExecutable(StepExecutabilityPrecondition executabilityPrecondition) {
    return executabilityPrecondition.isStepExecutable(afabInput);
  }

  public void prepareSession() {
    try {
      loginManager.prepareSession();
    } catch (LoginError le) {
      log.error("Error: {}. Trying to process replication again", le.getMessage());
      loginManager.prepareSession();
    }
  }

  public void writeToZipAndStore(boolean isSuccess) {
    baseManager.writeToZipAndStore(this, isSuccess);
  }


  public void cleanUpAfterProcessing() {
    baseManager.cleanUpAfterProcessing();
  }

  public void logExecutionTime(Instant start) {
    Instant end = Instant.now();
    log.info(
        "{} Elapsed time: {} sec.",
        afabInput.getCommissionNumber(),
        ElapsedTimeCalculator.calculateDurationInSeconds(start, end));
  }

  @Override
  public String getCommissionNumber() {
    return afabInput.getCommissionNumber();
  }

  @Override
  public Map<String, Object> getInputData() {
    return afabInput.getInputData();
  }

  public Map<String, Object> replicate(String stepName) {
    return baseManager.replicate(stepName, getInputData())
                      .getAccumulator();
  }

  public void processDisplayPage(String stepName) {
    baseManager.processDisplayPage(stepName, getInputData());
  }

  public void openOrder(String stepName) {
    baseManager.openOrder(stepName, getInputData(), container);
  }
}
