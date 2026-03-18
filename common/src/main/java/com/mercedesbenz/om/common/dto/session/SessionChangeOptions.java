package com.mercedesbenz.om.common.dto.session;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mercedesbenz.om.common.util.OmConstants;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionChangeOptions {

  private List<SessionChangeOption> options;

  @JsonIgnore
  public String getComponentList() {
    return options.stream()
                  .collect(Collectors.groupingBy(
                      SessionChangeOption::getType,
                      Collectors.mapping(
                          SessionChangeOption::getChangedComponent,
                          Collectors.mapping(
                              SessionComponent::getCodeId,
                              Collectors.joining(OmConstants.UNDERSCORE)))))
                  .entrySet()
                  .stream()
                  .map(entry -> entry.getKey()
                                     .getType() +
                      entry.getValue())
                  .collect(Collectors.joining(OmConstants.COMMA));
  }
}
