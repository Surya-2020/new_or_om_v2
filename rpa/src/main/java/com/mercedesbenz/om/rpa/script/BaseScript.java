package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import java.time.Instant;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BaseScript implements Script<EmptyRpaResult> {

  private final Step currentStep;

  BaseScript(Step currentStep) {
    this.currentStep = currentStep;
  }

  public BaseScript() {
    this.currentStep = (ScriptExecutables scriptExecutables) -> log.info("Script execution start");
  }

  BaseScript addStep(Step step) {
    return new BaseScript((ScriptExecutables scriptExecutables) -> {
      currentStep.execute(scriptExecutables);
      step.execute(scriptExecutables);
    });
  }


  @Override
  public Optional<EmptyRpaResult> executeWith(ScriptExecutables scriptExecutables) {

    var start = Instant.now();
    try {
      scriptExecutables.prepareSession();
      currentStep.execute(scriptExecutables);
    } catch (Exception e) {
      scriptExecutables.writeToZipAndStore(false);
      throw e;
    } finally {
      scriptExecutables.cleanUpAfterProcessing();
      scriptExecutables.logExecutionTime(start);
    }
    scriptExecutables.writeToZipAndStore(true);
    return Optional.of(new EmptyRpaResult());
  }

}
