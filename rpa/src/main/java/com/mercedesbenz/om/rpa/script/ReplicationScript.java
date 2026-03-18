package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.rpa.converter.Converter;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@EqualsAndHashCode
public class ReplicationScript implements Script<AfabDataReplicationDto> {

  private final ReplicationStep currentStep;


  public ReplicationScript(ReplicationStep currentStep) {
    this.currentStep = currentStep;
  }

  public ReplicationScript() {
    this.currentStep = (ScriptExecutables scriptExecutables) -> {
      log.info("Script execution start");
      return Collections.emptyMap();
    };
  }

  ReplicationScript addStep(ReplicationStep step) {
    return new ReplicationScript((ScriptExecutables scriptExecutables) -> {
      Map<String, Object> data = new HashMap<>();
      data.putAll(currentStep.execute(scriptExecutables));
      data.putAll(step.execute(scriptExecutables));
      return data;
    });
  }

  @Override
  public Optional<AfabDataReplicationDto> executeWith(ScriptExecutables scriptExecutables) {
    var start = Instant.now();
    Map<String, Object> data;
    try {
      scriptExecutables.prepareSession();
      data = currentStep.execute(scriptExecutables);

    } catch (Exception e) {
      scriptExecutables.writeToZipAndStore(false);
      throw e;
    } finally {
      scriptExecutables.cleanUpAfterProcessing();
      scriptExecutables.logExecutionTime(start);
      scriptExecutables.writeToZipAndStore(true);
    }
    return Optional.ofNullable(Converter.unconvert(AfabDataReplicationDto.class, data));
  }
}
