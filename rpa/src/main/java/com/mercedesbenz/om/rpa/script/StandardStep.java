package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.service.AfabInput;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

@Slf4j

public class StandardStep implements Step {

  private String stepName;

  private StepLoggingFunction executedStepLog = (Logger log, AfabInput input) -> log.info(
      "{} Executed step={}", input.getCommissionNumber(), stepName);

  public StandardStep(String stepName) {
    this.stepName = stepName;
  }

  public StandardStep(String stepName, StepLoggingFunction executedStepLog) {
    this.stepName = stepName;
    this.executedStepLog = executedStepLog;
  }

  @Override
  public void execute(ScriptExecutables scriptExecutables) {
    scriptExecutables.processPage(stepName);
    scriptExecutables.executeLogging(executedStepLog);
  }
}
