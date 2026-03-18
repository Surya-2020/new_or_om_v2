package com.mercedesbenz.om.rpa.script;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.manager.LoginManager;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.time.Instant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

@ExtendWith(MockitoExtension.class)
class ScriptExecutablesTest {

  @Mock
  private LoginManager loginManager;
  @Mock
  private BaseManager baseManager;
  @Mock
  private AfabInput afabInput;
  @Mock
  private ScreenshotContainer container;
  private ScriptExecutables scriptExecutables;

  @BeforeEach
  public void setUp() {
    scriptExecutables = ScriptExecutables.builder()
                                         .container(container)
                                         .afabInput(afabInput)
                                         .loginManager(loginManager)
                                         .baseManager(baseManager)
                                         .build();
  }

  @Test
  void should_log() {
    // given
    StepLoggingFunction stepLoggingFunction = (Logger log, AfabInput input) -> log.info(
        "CommissionNumber {}", input.getCommissionNumber());
    // when
    scriptExecutables.executeLogging(stepLoggingFunction);
    // then
    verify(afabInput).getCommissionNumber();
  }

  @Test
  void should_pauseAndWait() {
    // given
    Integer waitValue = Integer.MAX_VALUE;
    // when
    scriptExecutables.pauseAndWait(waitValue);
    // then
    verify(baseManager).pauseAndWait(waitValue);
  }

  @Test
  void should_processPage() {
    // given
    String stepName = "testStep";

    // when
    scriptExecutables.processPage(stepName);

    // then
    verify(baseManager).processPage(stepName, scriptExecutables);
  }

  @Test
  void should_processNewOrderInfoPage() {
    // given
    String stepName = "testStep";

    // when
    scriptExecutables.processNewOrderInfoPage(stepName);

    // then
    verify(baseManager).processNewOrderInfoPage(stepName, scriptExecutables);
  }

  @Test
  void should_checkIfNeedsToConfirmTheData() {
    // given
    String stepName = "testStep";

    // when
    scriptExecutables.checkIfNeedsToConfirmTheData(stepName);

    // then
    verify(baseManager).checkIfNeedsToConfirmTheData(stepName, scriptExecutables);
  }

  @Test
  void should_checkIfIsExecutable() {
    // given
    StepExecutabilityPrecondition executabilityPrecondition = (AfabInput input) ->
        afabInput.getCommissionNumber()
                 .length() > 5;
    when(afabInput.getCommissionNumber()).thenReturn("123456");

    // when
    boolean result = scriptExecutables.isExecutable(executabilityPrecondition);

    // then
    Assertions.assertTrue(result);
    verify(afabInput).getCommissionNumber();

  }

  @Test
  void should_prepareSession() {
    // given when
    scriptExecutables.prepareSession();
    // then
    verify(loginManager).prepareSession();
  }

  @Test
  void should_writeToZipAndStore() {
    // given
    boolean isSuccess = true;

    // when
    scriptExecutables.writeToZipAndStore(isSuccess);

    // then
    verify(baseManager).writeToZipAndStore(scriptExecutables, isSuccess);

  }

  @Test
  void should_cleanUpAfterProcessing() {
    // given when
    scriptExecutables.cleanUpAfterProcessing();
    // then
    verify(baseManager).cleanUpAfterProcessing();
  }

  @Test
  void should_logExecutionTime() {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(ScriptExecutables.class);
    Instant start = Instant.now()
                           .minusSeconds(5);
    when(afabInput.getCommissionNumber()).thenReturn("543");
    // when
    scriptExecutables.logExecutionTime(start);
    // then
    assertTrue(testLoggingHelper.contains("543 Elapsed time: 5 sec."));
  }
}
