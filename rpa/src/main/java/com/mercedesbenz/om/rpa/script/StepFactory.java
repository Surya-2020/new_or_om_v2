package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.service.AfabInput;
import java.util.Map;
import org.slf4j.Logger;

public class StepFactory {

  private static final Map<String, String> STEP_NAME_TO_ITERATIVE_NAME = Map
      .of("guForN3", "n3Relevant");
  private static final String START_INDEX_NAME_SUFFIX = "Start";
  private static final String LIMIT_NAME_SUFFIX = "Count";

  private StepFactory() {
  }

  protected static ConditionallyExecutedStep getConditionalStep(String stepName,
      StepExecutabilityPrecondition executionCondition) {
    return ConditionallyExecutedStep.builder()
                                    .stepName(stepName)
                                    .executabilityPrecondition(executionCondition)
                                    .build();
  }

  protected static ConditionallyExecutedStep getConditionalStep(String stepName, String indexName,
      StepExecutabilityPrecondition executionCondition) {
    return ConditionallyExecutedStep.builder()
                                    .stepName(stepName)
                                    .indexName(indexName)
                                    .executabilityPrecondition(executionCondition)
                                    .build();
  }

  protected static ConditionallyExecutedStep getHasLegacyCodeTypeNineStepFor(String name) {
    return ConditionallyExecutedStep
        .builder()
        .stepName(name)
        .preExecutionStepLog((Logger log, AfabInput input) -> log.info(
            "{} Order has legacy code type = 9 option, filling GU tab (step={})",
            input.getCommissionNumber(), name))
        .executedStepLog((Logger log, AfabInput input) -> log.info(
            "{} Processed GU tab for legacy code (step={})",
            input.getCommissionNumber(), name))
        .executabilityPrecondition(AfabInput::isLegacyCodeTypeNine)
        .build();
  }

  protected static ConditionallyExecutedIterativeStep getIterativeConditionalStep(String stepName,
      StepExecutabilityPrecondition executionCondition) {
    return ConditionallyExecutedIterativeStep
        .builder()
        .stepName(stepName)
        .startIndexName(getStartIndexName(stepName))
        .limitName(getLimitName(stepName))
        .executabilityPrecondition(executionCondition)
        .build();
  }

  private static String getStartIndexName(String stepName) {
    return STEP_NAME_TO_ITERATIVE_NAME.get(stepName) + START_INDEX_NAME_SUFFIX;
  }

  private static String getLimitName(String stepName) {
    return STEP_NAME_TO_ITERATIVE_NAME.get(stepName) + LIMIT_NAME_SUFFIX;
  }

  protected static void createAbeRelevantStep(ScriptExecutables scriptExecutables) {
    if (scriptExecutables.isExecutable(AfabInput::isAbhRelevant)) {

      scriptExecutables.executeLogging(
          (Logger log, AfabInput input) -> log.info("{}: Order is ABH relevant, filling GU tab",
              input.getCommissionNumber()));
      scriptExecutables.processPage("GU");
      scriptExecutables.processPage("UmfangUncollapse");
      scriptExecutables.processPageIteratively("UmfangIterative", "abhRelevantCount");
      scriptExecutables.processPage("GUSUBMIT");
      scriptExecutables.executeLogging(
          (Logger log, AfabInput input) -> log.info("{}: Processed GU tab for ABH relevant order",
              input.getCommissionNumber()));

      scriptExecutables.processPage("kaufmannischForABH");
      scriptExecutables.executeLogging(
          (Logger log, AfabInput input) -> log.info(
              "{}: Processed kaufmannisch tab for ABH relevant order",
              input.getCommissionNumber()));

      scriptExecutables.checkIfNeedsToConfirmTheData("confirmAndSave");
    }
  }

}
