package com.mercedesbenz.om.rpa.script;

import static com.mercedesbenz.om.rpa.script.StepFactory.getConditionalStep;
import static com.mercedesbenz.om.rpa.script.StepFactory.getHasLegacyCodeTypeNineStepFor;
import static com.mercedesbenz.om.rpa.script.StepFactory.getIterativeConditionalStep;
import static org.apache.commons.collections4.MapUtils.isNotEmpty;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.dto.rpa.EmptyRpaResult;
import com.mercedesbenz.om.rpa.exception.PageError;
import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.HashMap;
import java.util.Map;
import org.openqa.selenium.TimeoutException;
import org.slf4j.Logger;


public class ScriptFactory {

  private static final String TECHNICS_STEP_NAME = "technik";
  public static final int TEN_SECONDS_WAIT_TIME = 10;
  private static final String KUNDE_STEP_NAME = "kunde";
  private static final String ENDAUSLIEFERUNG_STEP_NAME = "endauslieferung";
  private static final String KAUFMANNISCH_STEP_NAME = "kaufmannisch";
  private static final String GU_UMFANG_FIRST_STEP_NAME = "GuUmfangFirst";
  private static final String GU_UMFANG_SECOND_STEP_NAME = "GuUmfangSecond";
  private static final String GU_SAVE_STEP_NAME = "guSave";
  private static final String KAUFMANNISCH_FOR_AUFBAUART_TWO_STEP_NAME = "kaufmannischForAufbauartTwo";
  private static final String ENDAUSLIEFERUNG_FOR_LIEFER_UB_STEP_NAME = "endauslieferungForLieferUB";
  private static final String PROZESS_STEP_NAME = "prozess";
  private static final String PROCESS_STEP_NAME = "process";
  private static final String TEXTE_PREISE_NK_STEP_NAME = "textePreiseNK";
  static final BaseScript FLEET_CREATION_SCRIPT = new BaseScript()
      .addStep(new InitialCreationStep())
      .addStep(new StandardStep(KUNDE_STEP_NAME))
      .addStep(new StandardStep(TECHNICS_STEP_NAME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_STEP_NAME))
      .addStep(new StandardStep(KAUFMANNISCH_STEP_NAME))
      .addStep(new StandardStep(TEXTE_PREISE_NK_STEP_NAME))
      .addStep(new StandardStep(PROZESS_STEP_NAME));
  static final BaseScript BWFPS_SCRIPT = new BaseScript()
      .addStep(new InitialCreationStep())
      .addStep(new StandardStep(KUNDE_STEP_NAME))
      .addStep(new StandardStep(TECHNICS_STEP_NAME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_STEP_NAME))
      .addStep(new StandardStep(KAUFMANNISCH_STEP_NAME))
      .addStep(getConditionalStep("confirmAndNext", AfabInput::isCgFinancing))
      .addStep(StepFactory::createAbeRelevantStep)
      .addStep(new StandardStep(TEXTE_PREISE_NK_STEP_NAME))
      .addStep(getConditionalStep("kundeForLeasing", AfabInput::isLeasing))
      .addStep(getConditionalStep("preGuForN3", AfabInput::isN3Relevant))
      .addStep(getIterativeConditionalStep("guForN3", AfabInput::isN3Relevant))
      .addStep(getConditionalStep("GUSUBMIT", AfabInput::isN3Relevant))
      .addStep(new StandardStep(PROZESS_STEP_NAME));
  private static final String OPEN_ORDER_STEP_NAME = "open_order";
  private static final String BEARBEITUNGSVOLUMEN_STEP_NAME = "bearbeitungsvolumen";
  static final BaseScript STANDARD_AMENDMENT_SCRIPT = new BaseScript()
      .addStep(scriptExecutables -> scriptExecutables.executeLogging(
          (logger, afabInput) -> logger.info("{} Opening afab for amendment. . . {}",
              afabInput.getCommissionNumber(), afabInput.getInputData())))
      .addStep(new StandardStep(BEARBEITUNGSVOLUMEN_STEP_NAME))

      .addStep(scriptExecutables -> scriptExecutables.openOrder(OPEN_ORDER_STEP_NAME))
      .addStep(new StandardStep(KUNDE_STEP_NAME))
      .addStep(new StandardStep(TECHNICS_STEP_NAME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_STEP_NAME))
      .addStep(new StandardStep(PROCESS_STEP_NAME));
  static final BaseScript ENHANCE_AMENDMENT_SCRIPT = new BaseScript()
      .addStep(scriptExecutables -> scriptExecutables.executeLogging(
          (logger, afabInput) -> logger.info("{} Opening afab for amendment. . . {}",
              afabInput.getCommissionNumber(), afabInput.getInputData())))
      .addStep(new StandardStep("vvs"))
      .addStep(scriptExecutables -> scriptExecutables.openOrder(OPEN_ORDER_STEP_NAME))
      .addStep(new StandardStep("reservieren_buchen"))
      .addStep(new StandardStep("abbrechen"))
      .addStep(new WaitStep(TEN_SECONDS_WAIT_TIME))
      .addStep(new StandardStep(BEARBEITUNGSVOLUMEN_STEP_NAME))
      .addStep(new StandardStep("auftragstausch"))
      .addStep(scriptExecutables -> scriptExecutables
          .checkIfNeedsToConfirmTheData("confirm_and_next"))
      .addStep(new StandardStep(KUNDE_STEP_NAME))
      .addStep(new StandardStep(TECHNICS_STEP_NAME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_STEP_NAME))
      .addStep(new StandardStep(KAUFMANNISCH_STEP_NAME))
      .addStep(new StandardStep(PROCESS_STEP_NAME));
  private static final String HINWEIS_STEP_NAME = "hinweis";
  static final ReplicationScript FULL_REPLICATION_SCRIPT = new ReplicationScript()
      .addStep(
          (ScriptExecutables scriptExecutables) -> {
            Logger log = scriptExecutables.getLogger();
            String commissionNumber = scriptExecutables.getCommissionNumber();
            Map<String, Object> result = new HashMap<>();
            log.info(
                "{} Opening afab for replication . . . {}\n", commissionNumber,
                scriptExecutables.getInputData());
            boolean processAnzeige = true;
            try {
              scriptExecutables.processDisplayPage("display_order");
              log.info("{} Processed display order", commissionNumber);
            } catch (PageError e) {
              log.info("{} The order is not productive, proceeding to bearbeitungsvolumen",
                  commissionNumber);
              scriptExecutables.processPage("schliessen");
              processAnzeige = false;
            }
            if (processAnzeige) {
              try {
                result.putAll(scriptExecutables.replicate(TECHNICS_STEP_NAME));
                log.info("{} Processed technik", commissionNumber);

                result.putAll(scriptExecutables.replicate("termine"));
                log.info("{} Processed termine", commissionNumber);

                result.putAll(scriptExecutables.replicate(KAUFMANNISCH_STEP_NAME));

                result.putAll(scriptExecutables.replicate("textePreiseNk"));
                log.info("{} Processed textePreiseNk", commissionNumber);

                result.putAll(scriptExecutables.replicate("zulassung"));
                log.info("{} Processed zulassung", commissionNumber);

                result.putAll(scriptExecutables.replicate("header"));
                log.info("{} Processed header", commissionNumber);

                scriptExecutables.processPage("schliessen");
                log.info("{} Closed order view (anzeigen)", commissionNumber);
              } catch (Exception e) {
                log.error("{} Did not manage to process order in anzeige. Error: {}",
                    commissionNumber,
                    e.getMessage());
              }
            }
            try {
              scriptExecutables.processPage(BEARBEITUNGSVOLUMEN_STEP_NAME);

              result.putAll(scriptExecutables.replicate(HINWEIS_STEP_NAME));
              log.info("{} Opened order in bearbeitungsvolumen", commissionNumber);

              scriptExecutables.processPage(OPEN_ORDER_STEP_NAME);

              result.putAll(scriptExecutables.replicate("gu_in_bearbeitungsvolumen"));
              log.info("{} Processed gu in bearbeitungsvolumen", commissionNumber);

              result.
                  putAll(scriptExecutables.replicate("endauslieferung_in_bearbeitungsvolumen"));
              log.info("{} Processed endauslieferung in bearbeitungsvolumen", commissionNumber);
            } catch (TimeoutException e) {
              log.error(
                  "{} Did not manage to process order in bearbeitungsvolumen; Check if order exists in Afab. Error: {}",
                  commissionNumber, e.getMessage());
            }
            return result;

          });
  static final ReplicationScript STATUS_REPLICATION_SCRIPT = new ReplicationScript()
      .addStep(
          (ScriptExecutables scriptExecutables) -> {
            Logger log = scriptExecutables.getLogger();
            String commissionNumber = scriptExecutables.getCommissionNumber();
            Map<String, Object> result = new HashMap<>();
            log.info("{} Opening afab for replication . . . {}", commissionNumber,
                scriptExecutables.getInputData());
            try {
              scriptExecutables.processPage(BEARBEITUNGSVOLUMEN_STEP_NAME);

              result.putAll(scriptExecutables.replicate(HINWEIS_STEP_NAME));
              log.info("{} Opened order in bearbeitungsvolumen", commissionNumber);

            } catch (TimeoutException e) {
              log.error(
                  "{} Did not manage to process order in bearbeitungsvolumen; Check if order exists in Afab. Error: {}",
                  commissionNumber, e.getMessage());
            }
            if (isNotEmpty(result)) {
              return result;
            } else {
              throw new UnsupportedOperationException(
                  "Not found order for given commission number: " + commissionNumber);
            }
          });
  private static final int THREE_SECONDS_WAIT_TIME = 3;
  static final BaseScript RENTAL_CREATION_SCRIPT = new BaseScript()
      .addStep(new InitialCreationStep())
      .addStep(new StandardStep(KUNDE_STEP_NAME))
      .addStep(new StandardStep(TECHNICS_STEP_NAME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_STEP_NAME))
      .addStep(new StandardStep(KAUFMANNISCH_STEP_NAME))
      .addStep(getHasLegacyCodeTypeNineStepFor(GU_UMFANG_FIRST_STEP_NAME))
      .addStep(getHasLegacyCodeTypeNineStepFor(GU_UMFANG_SECOND_STEP_NAME))
      .addStep(new StandardStep(GU_SAVE_STEP_NAME))
      .addStep(new StandardStep(KAUFMANNISCH_FOR_AUFBAUART_TWO_STEP_NAME))
      .addStep(new WaitStep(THREE_SECONDS_WAIT_TIME))
      .addStep(new StandardStep(ENDAUSLIEFERUNG_FOR_LIEFER_UB_STEP_NAME))
      .addStep(new StandardStep(PROZESS_STEP_NAME));

  private ScriptFactory() {
  }

  public static Script<AfabDataReplicationDto> getFullReplicationScript() {
    return FULL_REPLICATION_SCRIPT;
  }

  public static Script<AfabDataReplicationDto> getStatusReplicationScript() {
    return STATUS_REPLICATION_SCRIPT;
  }

  public static Script<EmptyRpaResult> getRentalCreationScript() {
    return RENTAL_CREATION_SCRIPT;
  }

  public static Script<EmptyRpaResult> getFleetCreationScript() {
    return FLEET_CREATION_SCRIPT;

  }

  public static Script<EmptyRpaResult> getStandardAmendmentScript() {
    return STANDARD_AMENDMENT_SCRIPT;
  }

  public static Script<EmptyRpaResult> getEnhancedAmendmentScript() {
    return ENHANCE_AMENDMENT_SCRIPT;
  }

  public static Script<EmptyRpaResult> getBwfpsCreationScript() {
    return BWFPS_SCRIPT;
  }
}
