package com.mercedesbenz.om.rpa.script;

import java.util.Optional;

public interface Script<T> {

  Optional<T> executeWith(ScriptExecutables scriptExecutables);
}
