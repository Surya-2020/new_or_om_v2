package com.mercedesbenz.om.common.dto.page;

import com.mercedesbenz.om.common.exception.InvalidPagination;
import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilterDto {

  private String column;
  private List<String> values;

  public String getColumn() {
    return Optional.ofNullable(column)
                   .orElseThrow(InvalidPagination::new);
  }

  public List<String> getValues() {
    return Optional.ofNullable(values)
                   .orElseThrow(InvalidPagination::new);
  }
}
