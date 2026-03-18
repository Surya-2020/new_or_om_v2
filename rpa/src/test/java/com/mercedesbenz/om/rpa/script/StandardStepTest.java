package com.mercedesbenz.om.rpa.script;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;


class StandardStepTest {

  @Test
  void should_execute_whenCreatedForStepNameOnly() {
    // given
    String stepName = "testStep";
    StandardStep standardStep = new StandardStep(stepName);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor.forClass(
        StepLoggingFunction.class);

    // when
    standardStep.execute(scriptExecutables);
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
  void should_execute_whenCreatedForStepNameAndLogging() {
    // given
    String stepName = "testStep";
    StepLoggingFunction stepLoggingFunction = (Logger log, AfabInput input) -> log.info(
        "Test {}", input.getCommissionNumber());
    StandardStep standardStep = new StandardStep(stepName,
        stepLoggingFunction);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);

    // when
    standardStep.execute(scriptExecutables);
    // then
    verify(scriptExecutables).processPage(stepName);
    verify(scriptExecutables).executeLogging(stepLoggingFunction);
  }
}
