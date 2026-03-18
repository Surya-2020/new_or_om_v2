package com.mercedesbenz.om.rpa.loader;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.ElementType;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;


@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@JsonDeserialize(using = BaseConfigDeserializer.class)
public class IterativeElementDefinition extends BaseConfig {

  String value = StringUtils.EMPTY;
  ElementType elType;
  String selector;
  SelectorType selectorType;


  public void interact(final Driver driver, final Integer index,
      final Map<String, Object> inputValues) {
    elType.getElement(driver, getBy(index), inputValues.get(String.format(value, index)))
          .proceed();
  }

  private By getBy(final Integer index) {
    return selectorType.getLocator(String.format(selector, index));
  }


}
