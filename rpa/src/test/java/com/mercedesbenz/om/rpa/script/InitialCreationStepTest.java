package com.mercedesbenz.om.rpa.script;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;

class InitialCreationStepTest {

  @Test
  void should_execute_whenCreatedForStepNameOnly() {
    // given
    InitialCreationStep initialCreationStep = new InitialCreationStep();
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor.forClass(
        StepLoggingFunction.class);

    // when
    initialCreationStep.execute(scriptExecutables);
    // then

    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables, times(2)).executeLogging(stepLoggingFunctionArgumentCaptor.capture());
    List<StepLoggingFunction> capturedValues = stepLoggingFunctionArgumentCaptor.getAllValues();
    assertTrue(capturedValues.stream()
                             .allMatch(Objects::nonNull));
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(InitialCreationStep.class);
    capturedValues.forEach(
        stepLoggingFunction -> stepLoggingFunction.log(testLoggingHelper.getLogger(),
            AfabInput.builder()
                     .commissionNumber("123")
                     .inputData(Map.of("A", "B"))
                     .build()));
    assertTrue(testLoggingHelper.contains("123 Opening afab . . . {A=B}"));
    assertTrue(testLoggingHelper.contains("123 Starting a new order "));

  }

  @Test
  void should_execute_whenCreatedForStepNameAndLogging() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    StepLoggingFunction stepLoggingFunction = (Logger log, AfabInput input) -> log.info(
        "Test {}", input.getCommissionNumber());
    InitialCreationStep initialCreationStep = new InitialCreationStep(stepLoggingFunction);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor.forClass(
        StepLoggingFunction.class);
    // when
    initialCreationStep.execute(scriptExecutables);
    // then

    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables, times(2)).executeLogging(stepLoggingFunctionArgumentCaptor.capture());
    List<StepLoggingFunction> capturedValues = stepLoggingFunctionArgumentCaptor.getAllValues();
    assertTrue(capturedValues.stream()
                             .allMatch(Objects::nonNull));
    assertTrue(capturedValues.contains(stepLoggingFunction));
  }
}
