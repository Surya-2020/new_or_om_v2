package com.mercedesbenz.om.rpa.script;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.rpa.service.AfabInput;
import lombok.Builder;
import lombok.NonNull;
import org.slf4j.Logger;

@Builder
public class ConditionallyExecutedIterativeStep implements Step {

  @NonNull
  private String stepName;
  private String startIndexName;
  @NonNull
  private String limitName;

  private StepLoggingFunction preExecutionStepLog;

  private StepLoggingFunction executedStepLog;
  @NonNull
  private StepExecutabilityPrecondition executabilityPrecondition;

  @Override
  public void execute(ScriptExecutables scriptExecutables) {
    if (isExecutable(scriptExecutables)) {
      if (nonNull(preExecutionStepLog)) {
        scriptExecutables.executeLogging(preExecutionStepLog);
      }

      scriptExecutables.processPageIteratively(stepName, startIndexName, limitName);

      logStepExecuted(scriptExecutables);
    }
  }

  private boolean isExecutable(ScriptExecutables scriptExecutables) {
    return Boolean.TRUE.equals(scriptExecutables.isExecutable(executabilityPrecondition));
  }

  private void logStepExecuted(ScriptExecutables scriptExecutables) {
    if (nonNull(executedStepLog)) {
      scriptExecutables.executeLogging(executedStepLog);
    } else {
      scriptExecutables.executeLogging((Logger log, AfabInput input) -> log.info(
          "{} Executed step={}", input.getCommissionNumber(), stepName));
    }
  }
}
