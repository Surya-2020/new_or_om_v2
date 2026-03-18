package com.mercedesbenz.om.rpa.script;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

class WaitStepTest {

  @Test
  void should_execute() {
    // given
    int waitValue = 1;
    WaitStep waitStep = new WaitStep(waitValue);
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    // when
    waitStep.execute(scriptExecutables);
    // then
    verify(scriptExecutables).pauseAndWait(waitValue);
  }
}
