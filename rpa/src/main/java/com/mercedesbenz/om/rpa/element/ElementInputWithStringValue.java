package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import org.openqa.selenium.By;

public interface ElementInputWithStringValue {

  Driver getDriver();

  By getLocator();

  String getStringValue();

}
