package com.mercedesbenz.om.rpa.loader;

import java.util.List;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class PageDefinition {

  private String url = StringUtils.EMPTY;
  private List<BaseConfig> elements;
}
