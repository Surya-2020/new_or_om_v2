package com.mercedesbenz.om.rpa.script;

import com.mercedesbenz.om.rpa.service.AfabInput;
import org.slf4j.Logger;

public interface StepLoggingFunction {

  void log(Logger logger, AfabInput afabInput);

}
