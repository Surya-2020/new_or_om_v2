package com.mercedesbenz.om.rpa.element;

import com.mercedesbenz.om.rpa.driver.Driver;
import java.util.List;
import org.openqa.selenium.By;

public interface ElementInputWithListValue {

  Driver getDriver();

  By getLocator();

  List<String> getListValue();

}
