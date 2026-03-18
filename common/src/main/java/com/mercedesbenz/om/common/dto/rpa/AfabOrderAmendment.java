package com.mercedesbenz.om.common.dto.rpa;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public interface AfabOrderAmendment extends AfabOrderInput {

  void validate(Consumer<AfabOrderAmendment> validation);

  Map<String, Object> convert(Function<AfabOrderAmendment, Map<String, Object>> converter);

}
