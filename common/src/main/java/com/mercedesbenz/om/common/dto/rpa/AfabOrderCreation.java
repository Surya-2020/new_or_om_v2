package com.mercedesbenz.om.common.dto.rpa;

import java.util.Map;
import java.util.function.Function;

public interface AfabOrderCreation extends AfabOrderInput {

  String getCommissionNumber();

  String getBaumuster();

  void validate(AfabInputValidator<AfabOrderCreation> validation);

  Map<String, Object> convert(Function<AfabOrderCreation, Map<String, Object>> converter);

}
