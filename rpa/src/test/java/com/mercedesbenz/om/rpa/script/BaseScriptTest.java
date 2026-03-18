package com.mercedesbenz.om.rpa.script;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;


class BaseScriptTest {


  @Test
  void should_executeInitialStep() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(BaseScript.class);
    BaseScript baseScript = new BaseScript();
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    // when
    baseScript.executeWith(scriptExecutables);
    // then
    assertTrue(testLoggingHelper.contains("Script execution start"));
    verify(scriptExecutables).writeToZipAndStore(true);
    verify(scriptExecutables).logExecutionTime(any());
    verify(scriptExecutables).prepareSession();
    verify(scriptExecutables).cleanUpAfterProcessing();
  }

  @Test
  void should_executeInitialStepWithAddedStep() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(BaseScript.class);
    BaseScript baseScript = new BaseScript();
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    baseScript.addStep(ScriptExecutables::prepareSession);
    // when
    baseScript.executeWith(scriptExecutables);
    // then
    assertTrue(testLoggingHelper.contains("Script execution start"));
    verify(scriptExecutables).writeToZipAndStore(true);
    verify(scriptExecutables).logExecutionTime(any());
    verify(scriptExecutables).prepareSession();
    verify(scriptExecutables).cleanUpAfterProcessing();
  }

  @Test
  void should_addStep() {
    // given
    BaseScript baseScript = new BaseScript(ScriptExecutables::prepareSession);

    // when
    BaseScript result = baseScript.addStep(ScriptExecutables::prepareSession);
    // then
    assertNotEquals(baseScript, result);
    result.executeWith(mock(ScriptExecutables.class));
  }

  @Test
  void should_executeGivenInitialStepAndAddedStep() {
    // given
    String firstStep = "first";
    String secondStep = "second";
    BaseScript baseScript = new BaseScript(se -> se.processPage(firstStep)).
        addStep(se -> se.processPage(secondStep));
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);

    // when
    baseScript.executeWith(scriptExecutables);

    // then
    verify(scriptExecutables).writeToZipAndStore(true);
    verify(scriptExecutables).logExecutionTime(any());
    verify(scriptExecutables).prepareSession();
    verify(scriptExecutables).cleanUpAfterProcessing();
    verify(scriptExecutables).processPage(firstStep);
    verify(scriptExecutables).processPage(secondStep);
  }

  @Test
  void should_handleException() {
    // given
    String expectedExceptionMessage = "Test message";
    BaseScript baseScript = new BaseScript(se -> {
      throw new RuntimeException(expectedExceptionMessage);
    });
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);

    // when
    RuntimeException result = assertThrows(RuntimeException.class,
        () -> baseScript.executeWith(scriptExecutables));

    // then
    assertEquals(expectedExceptionMessage, result.getMessage());
    verify(scriptExecutables).writeToZipAndStore(false);
    verify(scriptExecutables).logExecutionTime(any());
    verify(scriptExecutables).prepareSession();
    verify(scriptExecutables).cleanUpAfterProcessing();

  }
}
