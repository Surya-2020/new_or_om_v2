package com.mercedesbenz.om.common.dto.page;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mercedesbenz.om.common.exception.InvalidPagination;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageableRequest {

  private String searchValue;
  private SortDto sorting;
  private List<FilterDto> filtering;
  @JsonProperty(required = true)
  private PageDto pageable;

  public String getSearchValue() {
    return Optional.ofNullable(searchValue)
                   .orElse(StringUtils.EMPTY);
  }

  public List<FilterDto> getFiltering() {
    return Optional.ofNullable(filtering)
                   .orElse(Collections.emptyList());
  }

  public PageDto getPageable() {
    return Optional.ofNullable(pageable)
                   .orElseThrow(InvalidPagination::new);
  }
}
