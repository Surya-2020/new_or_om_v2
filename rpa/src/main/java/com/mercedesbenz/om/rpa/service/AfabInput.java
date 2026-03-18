package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.util.OmConstants;
import java.util.EnumMap;
import java.util.Map;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
public class AfabInput {

  private static final int MINIMAL_LIMIT = 0;
  @NonNull
  private String commissionNumber;
  @NonNull
  private Map<String, Object> inputData;
  private boolean leasing;
  private boolean n3Relevant;
  private boolean abhRelevant;
  private boolean legacyCodeTypeNine;
  @Builder.Default
  private Map<ConditionalParameter, Boolean> conditionalParameterToResult =
      new EnumMap<>(ConditionalParameter.class);

  public void addConditionalParameter(ConditionalParameter name, boolean value) {
    conditionalParameterToResult.put(name, value);
  }

  public boolean isConditionIsMetFor(ConditionalParameter name) {
    return conditionalParameterToResult.containsKey(name) && conditionalParameterToResult.get(name);
  }

  public int getIterationLimitFor(String iterationLimitName) {
    return (Integer) inputData.getOrDefault(iterationLimitName, MINIMAL_LIMIT);

  }
  public int getStartIndexFor(String iterationLimitName) {
    return inputData.containsKey(iterationLimitName)
        ? (Integer) inputData.get(iterationLimitName)
        : 0;
  }

  public Integer getIndexFor(String indexName) {
    return (Integer) inputData.get(indexName);
  }

  public boolean isCgFinancing() {
    return inputData.getOrDefault("finanzierung", StringUtils.EMPTY)
                    .equals(OmConstants.FINANCING_CG);
  }

  public enum ConditionalParameter {
    LEASING,
    N3_RELEVANT,
    ABH_RELEVANT,
    LEGACY_CODE_TYPE_NINE,
  }
}
