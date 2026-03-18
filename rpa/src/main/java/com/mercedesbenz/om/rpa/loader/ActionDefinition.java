package com.mercedesbenz.om.rpa.loader;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.mercedesbenz.om.rpa.action.ActionType;
import com.mercedesbenz.om.rpa.container.ScreenshotContainer;
import com.mercedesbenz.om.rpa.driver.Driver;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@JsonDeserialize(using = BaseConfigDeserializer.class)
public class ActionDefinition extends BaseConfig {

  private ActionType actionType;

  public void take(Driver driver, ScreenshotContainer container) {
    actionType.getAction(driver, container)
              .take();
  }

}
