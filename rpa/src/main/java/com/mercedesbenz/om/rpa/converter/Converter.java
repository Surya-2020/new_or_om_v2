package com.mercedesbenz.om.rpa.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Optional;

public class Converter {

  private Converter() {
  }

  public static <T> Map<String, Object> convert(T config) {
    TypeReference<Map<String, Object>> typeRef = new TypeReference<>() {
    };
    return new ObjectMapper().convertValue(config, typeRef);
  }

  public static <T> T unconvert(Class<T> clazz, Map<String, Object> map) {

    return Optional.ofNullable(map)
                   .map(stringObjectMap -> new ObjectMapper().convertValue(
                       stringObjectMap, clazz))
                   .orElse(null);

  }
}
