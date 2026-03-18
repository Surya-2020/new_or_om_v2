package com.mercedesbenz.om.common.dto.rpa;

@FunctionalInterface
public interface AfabInputValidator<T extends AfabOrderInput> {

  void validate(T t);
}
