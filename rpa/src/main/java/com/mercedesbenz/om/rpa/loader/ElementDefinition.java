package com.mercedesbenz.om.rpa.loader;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.element.BaseElement;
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
public class ElementDefinition extends BaseConfig {

  String value = StringUtils.EMPTY;
  ElementType elType;
  String selector;
  SelectorType selectorType;


  public void interact(final Driver driver, final Map<String, Object> inputValues) {
    elType.getElement(driver, getBy(), inputValues.get(value))
          .proceed();
  }

  public void interact(final Driver driver, final String inputValue) {
    elType.getElement(driver, getBy(), inputValue)
          .proceed();
  }

  public BaseElement getBaseElement(final Driver driver, final Object inputValue) {
    return elType.getElement(driver, getBy(), inputValue);
  }

  private By getBy() {
    return selectorType.getLocator(selector);
  }


}
