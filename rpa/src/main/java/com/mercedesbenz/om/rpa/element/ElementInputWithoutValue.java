package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import org.openqa.selenium.By;

public interface ElementInputWithoutValue {

  Driver getDriver();

  By getLocator();
}
