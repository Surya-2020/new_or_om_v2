package com.mercedesbenz.om.rpa.script;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;

class ConditionallyExecutedStepTest {

  @Test
  void should_execute_whenGivenConditionIsFulfilled() {
    // given
    String stepName = "testStep";
    ConditionallyExecutedStep conditionallyExecutedStep = getConditionallyExecutedStepFor(stepName,
        true);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(true);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor.forClass(
        StepLoggingFunction.class);

    // when
    conditionallyExecutedStep.execute(scriptExecutables);
    // then
    verify(scriptExecutables).processPage(stepName);
    verify(scriptExecutables).executeLogging(stepLoggingFunctionArgumentCaptor.capture());
    StepLoggingFunction stepLoggingFunction = stepLoggingFunctionArgumentCaptor.getValue();
    assertNotNull(stepLoggingFunction);
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(StandardStep.class);
    stepLoggingFunction.log(testLoggingHelper.getLogger(), AfabInput.builder()
                                                                    .commissionNumber("123")
                                                                    .inputData(
                                                                        Collections.emptyMap())
                                                                    .build());
    assertTrue(testLoggingHelper.contains("123 Executed step=testStep"));
  }


  @Test
  void should_notExecute_whenGivenConditionIsUnfulfilled() {
    // given
    String stepName = "testStep";
    ConditionallyExecutedStep conditionallyExecutedStep = getConditionallyExecutedStepFor(stepName,
        false);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(false);

    // when
    conditionallyExecutedStep.execute(scriptExecutables);

    // then
    verify(scriptExecutables, never()).processPage(stepName);
    verify(scriptExecutables, never()).executeLogging(any());

  }

  @Test
  void should_executeWithGivenPreAndExecutedStepLog() {
    // given
    String stepName = "testStep";
    StepLoggingFunction preStepLoggingFunction = (Logger log, AfabInput input) -> log.info(
        "Pre test {}", input.getCommissionNumber());
    StepLoggingFunction executedStepLoggingFunction = (Logger log, AfabInput input) -> log.info(
        "Executed test {}", input.getCommissionNumber());
    ConditionallyExecutedStep conditionallyExecutedStep = getConditionallyExecutedStepFor(stepName,
        preStepLoggingFunction,
        executedStepLoggingFunction);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(true);

    // when
    conditionallyExecutedStep.execute(scriptExecutables);

    // then
    verify(scriptExecutables).processPage(stepName);
    verify(scriptExecutables).executeLogging(preStepLoggingFunction);
    verify(scriptExecutables).executeLogging(executedStepLoggingFunction);
  }

  private static ConditionallyExecutedStep getConditionallyExecutedStepFor(String stepName,
      StepLoggingFunction preStepLoggingFunction, StepLoggingFunction executedStepLoggingFunction) {
    return ConditionallyExecutedStep.builder()
                                    .stepName(stepName)
                                    .executabilityPrecondition((AfabInput input) -> true)
                                    .preExecutionStepLog(preStepLoggingFunction)
                                    .executedStepLog(executedStepLoggingFunction)
                                    .build();
  }

  private static ConditionallyExecutedStep getConditionallyExecutedStepFor(String stepName,
      boolean result) {
    return ConditionallyExecutedStep.builder()
                                    .stepName(stepName)
                                    .executabilityPrecondition((AfabInput input) -> result)
                                    .build();
  }
}
