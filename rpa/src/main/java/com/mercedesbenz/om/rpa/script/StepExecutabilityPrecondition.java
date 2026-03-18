package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.service.AfabInput;

public interface StepExecutabilityPrecondition {

  boolean isStepExecutable(AfabInput afabInput);
}
