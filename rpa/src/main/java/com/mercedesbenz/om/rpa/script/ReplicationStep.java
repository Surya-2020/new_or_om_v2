package com.mercedesbenz.om.rpa.script;

import java.util.Map;

public interface ReplicationStep {

  Map<String, Object> execute(ScriptExecutables scriptExecutables);
}
