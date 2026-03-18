package com.mercedesbenz.om.rpa.script;

import static com.mercedesbenz.om.rpa.script.ScriptFactory.BWFPS_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.ENHANCE_AMENDMENT_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.FLEET_CREATION_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.FULL_REPLICATION_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.RENTAL_CREATION_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.STANDARD_AMENDMENT_SCRIPT;
import static com.mercedesbenz.om.rpa.script.ScriptFactory.STATUS_REPLICATION_SCRIPT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.openqa.selenium.TimeoutException;
import org.slf4j.Logger;

class ScriptFactoryTest {

  private static AfabInput getAfabInput() {
    return AfabInput.builder()
                    .commissionNumber("1234")
                    .inputData(Collections.emptyMap())
                    .build();
  }

  @Test
  void should_getRentalCreationScript_whenAllStepAreExecutable() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(true)
                                               .thenReturn(true);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getRentalCreationScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(RENTAL_CREATION_SCRIPT, result);
    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("kaufmannisch");
    verify(scriptExecutables).processPage("GuUmfangFirst");
    verify(scriptExecutables).processPage("GuUmfangSecond");
    verify(scriptExecutables).processPage("guSave");
    verify(scriptExecutables).processPage("kaufmannischForAufbauartTwo");
    verify(scriptExecutables).pauseAndWait(3);
    verify(scriptExecutables).processPage("endauslieferungForLieferUB");
    verify(scriptExecutables).processPage("prozess");
  }

  @Test
  void should_getRentalCreationScript_whenAllStepAreNotExecutable() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(false);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getRentalCreationScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(RENTAL_CREATION_SCRIPT, result);
    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("kaufmannisch");
    verify(scriptExecutables, never()).processPage("GuUmfangFirst");
    verify(scriptExecutables, never()).processPage("GuUmfangSecond");
    verify(scriptExecutables).processPage("guSave");
    verify(scriptExecutables).processPage("kaufmannischForAufbauartTwo");
    verify(scriptExecutables).pauseAndWait(3);
    verify(scriptExecutables).processPage("endauslieferungForLieferUB");
    verify(scriptExecutables).processPage("prozess");
  }

  @Test
  void should_getFleetCreationScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getFleetCreationScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(FLEET_CREATION_SCRIPT, result);
    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("kaufmannisch");
    verify(scriptExecutables).processPage("textePreiseNK");
    verify(scriptExecutables).processPage("prozess");
  }

  @Test
  void should_getBwfpsCreationScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.isExecutable(any())).thenReturn(true);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor
        .forClass(StepLoggingFunction.class);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getBwfpsCreationScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(BWFPS_SCRIPT, result);
    verify(scriptExecutables).processNewOrderInfoPage("new_order");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("weiter");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("kaufmannisch");
    verify(scriptExecutables).processPage("confirmAndNext");
    verify(scriptExecutables).processPage("GU");
    verify(scriptExecutables).processPage("UmfangUncollapse");
    verify(scriptExecutables).processPageIteratively("UmfangIterative", "abhRelevantCount");
    verify(scriptExecutables, times(2)).processPage("GUSUBMIT");
    verify(scriptExecutables).processPage("textePreiseNK");
    verify(scriptExecutables).processPage("prozess");
    verify(scriptExecutables, times(6)).isExecutable(any());
    verify(scriptExecutables, times(16))
        .executeLogging(stepLoggingFunctionArgumentCaptor.capture());
    TestLoggingHelper logger = TestLoggingHelper.create(ScriptExecutables.class);
    List<StepLoggingFunction> capturedStepLoggingFunctions = stepLoggingFunctionArgumentCaptor.getAllValues();
    capturedStepLoggingFunctions
        .forEach(loggingFunction -> loggingFunction.log(logger.getLogger(), getAfabInput()));
    assertTrue(logger.contains("1234: Order is ABH relevant, filling GU tab"));
    assertTrue(logger.contains("1234: Processed GU tab for ABH relevant order"));
    assertTrue(logger.contains("1234: Processed kaufmannisch tab for ABH relevant order"));
  }

  @Test
  void should_getStandardAmendmentScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor
        .forClass(StepLoggingFunction.class);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getStandardAmendmentScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(STANDARD_AMENDMENT_SCRIPT, result);
    verify(scriptExecutables, times(6)).executeLogging(stepLoggingFunctionArgumentCaptor.capture());
    verify(scriptExecutables).processPage("bearbeitungsvolumen");
    verify(scriptExecutables).openOrder("open_order");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("process");
    TestLoggingHelper logger = TestLoggingHelper.create(ScriptExecutables.class);
    List<StepLoggingFunction> capturedStepLoggingFunctions = stepLoggingFunctionArgumentCaptor.getAllValues();
    capturedStepLoggingFunctions
        .forEach(loggingFunction -> loggingFunction.log(logger.getLogger(), getAfabInput()));
    assertTrue(logger.contains("1234 Opening afab for amendment. . . {}"));
  }

  @Test
  void should_getEnhancedAmendmentScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    ArgumentCaptor<StepLoggingFunction> stepLoggingFunctionArgumentCaptor = ArgumentCaptor
        .forClass(StepLoggingFunction.class);

    // when
    Script<EmptyRpaResult> result = ScriptFactory.getEnhancedAmendmentScript();
    result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(ENHANCE_AMENDMENT_SCRIPT, result);
    verify(scriptExecutables, times(11)).executeLogging(
        stepLoggingFunctionArgumentCaptor.capture());
    verify(scriptExecutables).processPage("vvs");
    verify(scriptExecutables).openOrder("open_order");
    verify(scriptExecutables).processPage("reservieren_buchen");
    verify(scriptExecutables).processPage("abbrechen");
    verify(scriptExecutables).pauseAndWait(10);
    verify(scriptExecutables).processPage("bearbeitungsvolumen");
    verify(scriptExecutables).processPage("auftragstausch");
    verify(scriptExecutables).checkIfNeedsToConfirmTheData("confirm_and_next");
    verify(scriptExecutables).processPage("kunde");
    verify(scriptExecutables).processPage("technik");
    verify(scriptExecutables).processPage("endauslieferung");
    verify(scriptExecutables).processPage("process");
    TestLoggingHelper logger = TestLoggingHelper.create(ScriptExecutables.class);
    List<StepLoggingFunction> capturedStepLoggingFunctions = stepLoggingFunctionArgumentCaptor.getAllValues();
    capturedStepLoggingFunctions
        .forEach(loggingFunction -> loggingFunction.log(logger.getLogger(), getAfabInput()));
    assertTrue(logger.contains("1234 Opening afab for amendment. . . {}"));
  }

  @Test
  void should_getStatusReplicationScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.getLogger()).thenReturn(mock(Logger.class));
    String hinweisValue = "hinweisValue";
    when(scriptExecutables.replicate(any())).thenReturn(Map.of("hinweis", hinweisValue));

    // when
    Script<AfabDataReplicationDto> result = ScriptFactory.getStatusReplicationScript();
    Optional<AfabDataReplicationDto> executionResult = result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(STATUS_REPLICATION_SCRIPT, result);
    verify(scriptExecutables).processPage("bearbeitungsvolumen");
    verify(scriptExecutables).replicate("hinweis");
    assertTrue(executionResult.isPresent());
    assertEquals(hinweisValue, executionResult.get()
                                              .getHinweis());
  }

  @Test
  void should_getStatusReplicationScript_handlingException() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.getLogger()).thenReturn(mock(Logger.class));
    doThrow(new TimeoutException("test")).when(scriptExecutables)
                                         .processPage("bearbeitungsvolumen");

    // when
    Script<AfabDataReplicationDto> result = ScriptFactory.getStatusReplicationScript();

    // then
    assertThrows(UnsupportedOperationException.class, () -> result.executeWith(scriptExecutables));
    assertNotNull(result);
    assertEquals(STATUS_REPLICATION_SCRIPT, result);
  }

  @Test
  void should_getFullReplicationScript() {
    // given
    ScriptExecutables scriptExecutables = mock(ScriptExecutables.class);
    when(scriptExecutables.getLogger()).thenReturn(mock(Logger.class));
    String hinweisValue = "hinweisValue";
    when(scriptExecutables.replicate(any())).thenReturn(Map.of("hinweis", hinweisValue));

    // when
    Script<AfabDataReplicationDto> result = ScriptFactory.getFullReplicationScript();
    Optional<AfabDataReplicationDto> executionResult = result.executeWith(scriptExecutables);

    // then
    assertNotNull(result);
    assertEquals(FULL_REPLICATION_SCRIPT, result);
    verify(scriptExecutables).processDisplayPage("display_order");
    verify(scriptExecutables).replicate("technik");
    verify(scriptExecutables).replicate("termine");
    verify(scriptExecutables).replicate("kaufmannisch");
    verify(scriptExecutables).replicate("textePreiseNk");
    verify(scriptExecutables).replicate("zulassung");
    verify(scriptExecutables).replicate("header");
    verify(scriptExecutables).processPage("schliessen");
    verify(scriptExecutables).processPage("bearbeitungsvolumen");
    verify(scriptExecutables).replicate("hinweis");
    verify(scriptExecutables).processPage("open_order");
    verify(scriptExecutables).replicate("gu_in_bearbeitungsvolumen");
    verify(scriptExecutables).replicate("endauslieferung_in_bearbeitungsvolumen");
    assertTrue(executionResult.isPresent());
    assertEquals(hinweisValue, executionResult.get()
                                              .getHinweis());
  }
}
