package com.mercedesbenz.om.rpa.loader;

import static java.util.Objects.nonNull;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.mercedesbenz.om.rpa.action.ActionType;
import com.mercedesbenz.om.rpa.element.ElementType;
import java.io.IOException;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

public class BaseConfigDeserializer extends StdDeserializer<BaseConfig> {

  private static final String TYPE_FIELD_NAME = "type";
  private static final String VALUE_FIELD_NAME = "value";
  private static final String ACTION_TYPE = "action";
  private static final String ITERATIVE_TYPE = "iterative";
  private static final String NAME_FIELD_NAME = "name";
  private static final String ACTION_TO_PERFORM_FIELD_NAME = "actionToPerform";
  private static final String SELECTOR_FIELD_NAME = "selector";
  private static final String EL_TYPE_FIELD_NAME = "elType";
  private static final String SELECTOR_TYPE_FIELD_NAME = "selectorType";

  public BaseConfigDeserializer() {
    this(null);
  }

  public BaseConfigDeserializer(Class<?> vc) {
    super(vc);
  }

  @Override
  public BaseConfig deserialize(JsonParser jp, DeserializationContext ctxt)
      throws IOException {
    JsonNode node = getNode(jp);
    BaseConfig baseConfig;
    if (isAction(node)) {
      baseConfig = ActionDefinition.builder()
                                   .actionType(mapToActionType(node))
                                   .name(mapToString(node, NAME_FIELD_NAME))
                                   .build();
    } else if (isIterativeElement(node)) {
      baseConfig = IterativeElementDefinition.builder()
                                             .name(mapToString(node, NAME_FIELD_NAME))
                                             .value(getValueOfValueField(node))
                                             .elType(mapToElementType(node))
                                             .selector(mapToString(node, SELECTOR_FIELD_NAME))
                                             .selectorType(mapToSelectorType(node))
                                             .build();
    } else {
      baseConfig = ElementDefinition.builder()
                                    .name(mapToString(node, NAME_FIELD_NAME))
                                    .value(getValueOfValueField(node))
                                    .elType(mapToElementType(node))
                                    .selector(mapToString(node, SELECTOR_FIELD_NAME))
                                    .selectorType(mapToSelectorType(node))
                                    .build();
    }
    return baseConfig;
  }

  private boolean isIterativeElement(JsonNode node) {
    JsonNode type = node.get(TYPE_FIELD_NAME);
    return nonNull(type) && Objects.equals(type.asText(), ITERATIVE_TYPE);
  }

  private static String mapToString(JsonNode node, String fieldName) {
    return node.get(fieldName)
               .asText();
  }

  private static ActionType mapToActionType(JsonNode node) {
    return ActionType.valueOf(mapToString(node, ACTION_TO_PERFORM_FIELD_NAME));
  }

  private static ElementType mapToElementType(JsonNode node) {
    return ElementType.valueOf(mapToString(node, EL_TYPE_FIELD_NAME));
  }

  private static SelectorType mapToSelectorType(JsonNode node) {
    return SelectorType.valueOf(mapToString(node, SELECTOR_TYPE_FIELD_NAME));
  }

  private static String getValueOfValueField(JsonNode node) {
    JsonNode nodeValue = node.get(VALUE_FIELD_NAME);
    return nonNull(nodeValue) ? nodeValue.asText() : StringUtils.EMPTY;
  }

  private static boolean isAction(JsonNode node) {
    JsonNode type = node.get(TYPE_FIELD_NAME);
    return nonNull(type) && Objects.equals(type.asText(), ACTION_TYPE);
  }

  private static JsonNode getNode(JsonParser jp) throws IOException {
    return jp.getCodec()
             .readTree(jp);
  }
}
