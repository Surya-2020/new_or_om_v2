package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.service.AfabInput;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

@Slf4j
public class InitialCreationStep implements Step {

  private final StepLoggingFunction openingAfabLog = (Logger logger, AfabInput afabInput) -> log.info(
      "{} Opening afab . . . {}", afabInput.getCommissionNumber(),
      afabInput.getInputData());
  private StepLoggingFunction executedStepLog = (Logger logger, AfabInput afabInput) -> log.info(
      "{} Starting a new order ", afabInput.getCommissionNumber());

  public InitialCreationStep() {
  }

  public InitialCreationStep(StepLoggingFunction executedStepLog) {
    this.executedStepLog = executedStepLog;
  }

  @Override
  public void execute(ScriptExecutables scriptExecutables) {
    scriptExecutables.executeLogging(openingAfabLog);
    scriptExecutables.processNewOrderInfoPage("new_order");
    scriptExecutables.checkIfNeedsToConfirmTheData("weiter");
    scriptExecutables.executeLogging(executedStepLog);
  }

}
