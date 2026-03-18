package com.mercedesbenz.om.rpa.loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import java.io.IOException;
import java.util.Map;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;


@Component
public class ConfigLoader {

  private static ObjectMapper getConfiguredObjectMapper() {
    var factory = new YAMLFactory();
    var om = new ObjectMapper(factory);
    var module = getSimpleModule();
    om.registerModule(module);
    om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    return om;
  }

  private static SimpleModule getSimpleModule() {
    var module = new SimpleModule();
    module.addDeserializer(BaseConfig.class, new BaseConfigDeserializer());
    return module;
  }

  @SneakyThrows
  public ConfigPages load(String filename) {
    Map<String, PageDefinition> pages = getPageByKey(filename);
    return ConfigPages.builder()
                      .value(pages)
                      .build();
  }

  private Map<String, PageDefinition> getPageByKey(String filename) throws IOException {
    var om = getConfiguredObjectMapper();
    return om.readValue(getClass().getClassLoader()
                                  .getResourceAsStream(filename), new TypeReference<>() {
    });
  }
}
