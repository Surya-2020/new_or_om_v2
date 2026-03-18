package com.mercedesbenz.om.rpa.script;

import lombok.AllArgsConstructor;
import lombok.NonNull;

@AllArgsConstructor
public class WaitStep implements Step {

  @NonNull
  private Integer secondsToWait;

  @Override
  public void execute(ScriptExecutables scriptExecutables) {
    scriptExecutables.pauseAndWait(secondsToWait);
  }
}
